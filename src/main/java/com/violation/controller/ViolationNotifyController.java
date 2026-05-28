package com.violation.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.violation.config.WxPayConfig;
import com.violation.dto.NotifyUrlRequest;
import com.violation.service.CreateViolationNotification;
import com.violation.service.DeleteViolationNotification;
import com.violation.service.QueryViolationNotification;
import com.violation.service.UpdateViolationNotification;
import com.violation.utils.ApiResponse;
import com.violation.utils.WXPayUtility;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import javax.servlet.http.HttpServletRequest;
import java.nio.charset.StandardCharsets;
import java.security.PublicKey;
import java.util.Base64;
import java.util.Enumeration;
import java.util.Map;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.io.FileInputStream;
import okhttp3.Headers;

import static com.violation.utils.WXPayUtility.loadPublicKeyFromPath;
import static com.violation.utils.WXPayUtility.parseNotification;

@RequestMapping("/wxpay")
@RestController
public class ViolationNotifyController {

    @Autowired
    private WxPayConfig wxPayConfig;

    private void printRequestHeadersAndParams(HttpServletRequest request) {
        System.out.println("========================================");
        System.out.println("========= 请求头 & 请求参数 信息 =========");
        System.out.println("========================================");

        // 1. 所有请求头（重点：微信支付验签相关头都在这里）
        System.out.println("1. 所有请求头：");
        Enumeration<String> headerNames = request.getHeaderNames();
        while (headerNames.hasMoreElements()) {
            String headerName = headerNames.nextElement();
            // 打印时对微信支付相关头做高亮（可选，方便快速定位）
            String highlight = headerName.startsWith("Wechatpay-") ? "【微信支付头】" : "";
            System.out.println("   " + highlight + headerName + ": " + request.getHeader(headerName));
        }

        // 2. URL参数/表单参数（注意：JSON请求体不在这，JSON体用@RequestBody的notifyBody）
        System.out.println("\n2. URL/表单请求参数：");
        Enumeration<String> paramNames = request.getParameterNames();
        if (paramNames.hasMoreElements()) {
            while (paramNames.hasMoreElements()) {
                String paramName = paramNames.nextElement();
                String[] paramValues = request.getParameterValues(paramName);
                System.out.println("   " + paramName + ": " + String.join(",", paramValues));
            }
        } else {
            System.out.println("   无URL/表单参数（JSON请求体请查看notifyBody变量）");
        }

        System.out.println("========================================");
    };
    /**
     * 子商户风险处置回调接口（基于 WXPayUtility）
     */
    @PostMapping("/query_violation_notify")
    public ResponseEntity<String> handleNotify(
            @RequestBody String notifyBody,
            @RequestHeader Map<String, String> headers,
            HttpServletRequest request) {
//        System.out.println(notifyBody);
//        System.out.println(wxPayConfig.getApiV3Key());
        Headers.Builder headersBuilder = new Headers.Builder();

        // 2. 遍历 Spring 注入的头信息 Map，添加到构建器
        // 注：Map 是单值的，因此用 add()/set() 均可，add() 更贴合 OkHttp 习惯
        for (Map.Entry<String, String> entry : headers.entrySet()) {
            String headerName = entry.getKey();
            String headerValue = entry.getValue();
            headersBuilder.add(headerName, headerValue);
            // 若需覆盖同键值，可用 set()：headersBuilder.set(headerName, headerValue);
        }

        // 3. 构建 okhttp3.Headers 对象（最终转换结果）
        okhttp3.Headers okHttpHeaders = headersBuilder.build();
        try {
            WXPayUtility.Notification notification = parseNotification(wxPayConfig.getApiV3Key(), wxPayConfig.getWechatPayPublicKeyId(),
                     loadPublicKeyFromPath(wxPayConfig.getWechatPayPublicKeyFilePath()), okHttpHeaders,
                    notifyBody);


            System.out.println(notification.getPlaintext());

            // 5. 处理业务逻辑
//            handleBusiness(notification);

            // 6. 返回成功应答
            return ResponseEntity.ok("{}");

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.ok("{}");
        }
    }

    /**
     * 业务处理：解析子商户违规信息
     */
    private void handleBusiness(String decryptedData) {
//        String subMchid = String.valueOf(decryptedData.sub_mchid); // 子商户号
//        String violationType = String.valueOf(decryptedData.get("punish_plan")); // 关闭商户收款功能
//        String handleResult = String.valueOf(decryptedData.get("risk_description")); // 交易停滞
//        System.out.printf("子商户[%s]违规：类型=%s，结果=%s%n", subMchid, violationType, handleResult);
    }

    @PostMapping("/create_violation")
    public ApiResponse createViolationNotify() {
        // TODO: 请准备商户开发必要参数，参考：https://pay.weixin.qq.com/doc/v3/partner/4013080340
        CreateViolationNotification client = new CreateViolationNotification(
                wxPayConfig.getMchid(),                // 商户号，是由微信支付系统生成并分配给每个商户的唯一标识符，商户号获取方式参考 https://pay.weixin.qq.com/doc/v3/partner/4013080340
                wxPayConfig.getCertificateSerialNo(),  // 商户API证书序列号，如何获取请参考 https://pay.weixin.qq.com/doc/v3/partner/4013058924
                wxPayConfig.getPrivateKeyFilePath(),     // 商户API证书私钥文件路径，本地文件路径
                wxPayConfig.getWechatPayPublicKeyId(), // 微信支付公钥ID，如何获取请参考 https://pay.weixin.qq.com/doc/v3/partner/4013038589
                wxPayConfig.getWechatPayPublicKeyFilePath()      // 微信支付公钥文件路径，本地文件路径
        );
        CreateViolationNotification.CreateViolationNotificationRequest request = new CreateViolationNotification.CreateViolationNotificationRequest();
        request.notifyUrl =  wxPayConfig.getNotifyUrl();
        try {
            CreateViolationNotification.ViolationNotification response = client.run(request);
            // TODO: 请求成功，继续业务逻辑
            System.out.println(response);
            return ApiResponse.success(response.notifyUrl);
        } catch (WXPayUtility.ApiException e) {
            // TODO: 请求失败，根据状态码执行不同的逻辑
            e.printStackTrace();
        }
        return ApiResponse.error();
    }

    @PostMapping("/delete_violation")
    public ApiResponse deleteViolationNotify() {
        // TODO: 请准备商户开发必要参数，参考：https://pay.weixin.qq.com/doc/v3/partner/4013080340
        DeleteViolationNotification client = new DeleteViolationNotification(
                wxPayConfig.getMchid(),                // 商户号，是由微信支付系统生成并分配给每个商户的唯一标识符，商户号获取方式参考 https://pay.weixin.qq.com/doc/v3/partner/4013080340
                wxPayConfig.getCertificateSerialNo(),  // 商户API证书序列号，如何获取请参考 https://pay.weixin.qq.com/doc/v3/partner/4013058924
                wxPayConfig.getPrivateKeyFilePath(),     // 商户API证书私钥文件路径，本地文件路径
                wxPayConfig.getWechatPayPublicKeyId(), // 微信支付公钥ID，如何获取请参考 https://pay.weixin.qq.com/doc/v3/partner/4013038589
                wxPayConfig.getWechatPayPublicKeyFilePath()      // 微信支付公钥文件路径，本地文件路径
        );

        try {
            client.run();
        } catch (WXPayUtility.ApiException e) {
            // TODO: 请求失败，根据状态码执行不同的逻辑
            e.printStackTrace();
        }
        return ApiResponse.success();
    }

    @PostMapping("/query_violation")
    public ApiResponse queryViolationNotify() {
        // TODO: 请准备商户开发必要参数，参考：https://pay.weixin.qq.com/doc/v3/partner/4013080340
        QueryViolationNotification client = new QueryViolationNotification(
                wxPayConfig.getMchid(),                // 商户号，是由微信支付系统生成并分配给每个商户的唯一标识符，商户号获取方式参考 https://pay.weixin.qq.com/doc/v3/partner/4013080340
                wxPayConfig.getCertificateSerialNo(),  // 商户API证书序列号，如何获取请参考 https://pay.weixin.qq.com/doc/v3/partner/4013058924
                wxPayConfig.getPrivateKeyFilePath(),     // 商户API证书私钥文件路径，本地文件路径
                wxPayConfig.getWechatPayPublicKeyId(), // 微信支付公钥ID，如何获取请参考 https://pay.weixin.qq.com/doc/v3/partner/4013038589
                wxPayConfig.getWechatPayPublicKeyFilePath()      // 微信支付公钥文件路径，本地文件路径
        );

        try {
            QueryViolationNotification.ViolationNotification response = client.run();
            // TODO: 请求成功，继续业务逻辑
            System.out.println(response);
            return ApiResponse.success(response.notifyUrl);
        } catch (WXPayUtility.ApiException e) {
            // TODO: 请求失败，根据状态码执行不同的逻辑
            e.printStackTrace();
        }
        return ApiResponse.error();
    }

    @PostMapping("/update_violation")
    public ApiResponse updateViolationNotify(@RequestBody NotifyUrlRequest notifyRequest) {
        // TODO: 请准备商户开发必要参数，参考：https://pay.weixin.qq.com/doc/v3/partner/4013080340
        UpdateViolationNotification client = new UpdateViolationNotification(
                wxPayConfig.getMchid(),                // 商户号，是由微信支付系统生成并分配给每个商户的唯一标识符，商户号获取方式参考 https://pay.weixin.qq.com/doc/v3/partner/4013080340
                wxPayConfig.getCertificateSerialNo(),  // 商户API证书序列号，如何获取请参考 https://pay.weixin.qq.com/doc/v3/partner/4013058924
                wxPayConfig.getPrivateKeyFilePath(),     // 商户API证书私钥文件路径，本地文件路径
                wxPayConfig.getWechatPayPublicKeyId(), // 微信支付公钥ID，如何获取请参考 https://pay.weixin.qq.com/doc/v3/partner/4013038589
                wxPayConfig.getWechatPayPublicKeyFilePath()      // 微信支付公钥文件路径，本地文件路径
        );
        UpdateViolationNotification.UpdateViolationNotificationRequest request = new UpdateViolationNotification.UpdateViolationNotificationRequest();
        request.notifyUrl =  notifyRequest.getNotifyUrl();
//        "https://www.weixin.qq.com/wxpay/pay.php";
        try {
            UpdateViolationNotification.ViolationNotification response = client.run(request);
            // TODO: 请求成功，继续业务逻辑
            System.out.println(response);
            return ApiResponse.success(response.notifyUrl);
        } catch (WXPayUtility.ApiException e) {
            // TODO: 请求失败，根据状态码执行不同的逻辑
            e.printStackTrace();
        }
        return ApiResponse.error();
    }

}