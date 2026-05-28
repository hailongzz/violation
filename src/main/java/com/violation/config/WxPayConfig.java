package com.violation.config;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.security.PrivateKey;
import java.security.PublicKey;


@Data
@Component
@ConfigurationProperties(prefix = "wxpay")
public class WxPayConfig {
    // 服务商商户号
    private String mchid;
//     APIv3密钥（用于解密V3接口的回调数据）
    private String apiV3Key;
    private String certificateSerialNo; // 商户API证书序列号
    private String privateKeyFilePath; // 商户API证书私钥文件路径，本地文件路径
    private String wechatPayPublicKeyId; // 微信支付公钥ID
    private String wechatPayPublicKeyFilePath;  //微信支付公钥文件路径
    private String notifyUrl;

}