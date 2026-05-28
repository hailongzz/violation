package com.violation.bankai;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 银行AI智能体控制器
 * 提供与用户交互的API接口
 */
@RestController
@RequestMapping("/api")
public class BankAIController {

    @Autowired
    private BankAIService bankAIService;

    /**
     * 聊天接口
     * 接收用户问题，返回AI回答
     * 
     * 请求体格式：{"question":"用户问题"}
     * 响应体格式：{"code":200,"answer":"回答内容"}
     * 
     * @param request 请求体，包含用户问题
     * @return 包含回答的响应
     */
    @PostMapping("/chat")
    public ResponseEntity<Map<String, Object>> chat(@RequestBody Map<String, String> request) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 获取用户问题
            String question = request.get("question");
            
            // 验证输入
            if (question == null || question.trim().isEmpty()) {
                response.put("code", 400);
                response.put("answer", "请输入问题内容");
                return ResponseEntity.badRequest().body(response);
            }
            
            // 调用AI服务处理问题
            String answer = bankAIService.processQuestion(question.trim());
            
            // 构建成功响应
            response.put("code", 200);
            response.put("answer", answer);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            // 处理异常情况
            response.put("code", 500);
            response.put("answer", "服务器内部错误：" + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
}
