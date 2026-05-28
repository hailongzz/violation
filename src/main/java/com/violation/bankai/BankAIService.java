package com.violation.bankai;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 银行AI智能体服务类
 * 集成RAG知识库检索和LLM调用功能
 */
@Service
public class BankAIService {

    @Autowired
    private BankKnowledgeBase knowledgeBase;

    @Autowired
    private RestTemplate restTemplate;

    /**
     * LLM服务端地址，从配置文件读取
     */
    @Value("${bankai.llm.url:http://localhost:8080/api/chat}")
    private String llmUrl;

    /**
     * LLM模型名称，从配置文件读取
     */
    @Value("${bankai.llm.model:gpt-3.5-turbo}")
    private String llmModel;

    /**
     * 检索知识库的最大条数
     */
    private static final int MAX_KNOWLEDGE_RESULTS = 2;

    /**
     * 处理用户问题的核心方法
     * 1. 使用RAG检索知识库获取相关上下文
     * 2. 构建提示词
     * 3. 调用LLM获取回答
     * 
     * @param question 用户问题
     * @return AI回答内容
     */
    public String processQuestion(String question) {
        // 1. 使用RAG检索知识库，获取相关上下文
        List<String> relevantKnowledge = knowledgeBase.searchByKeyword(question, MAX_KNOWLEDGE_RESULTS);
        
        // 2. 构建提示词（知识库上下文 + 用户问题）
        String prompt = buildPrompt(relevantKnowledge, question);
        
        // 3. 调用LLM获取回答
        return callLLM(prompt);
    }

    /**
     * 构建提示词
     * 将知识库上下文和用户问题拼接成完整的提示词
     * 
     * @param relevantKnowledge 检索到的相关知识
     * @param question 用户问题
     * @return 完整的提示词
     */
    private String buildPrompt(List<String> relevantKnowledge, String question) {
        StringBuilder promptBuilder = new StringBuilder();
        
        // 添加角色定义
        promptBuilder.append("你是一位专业的银行客服助手，请根据提供的知识库信息回答用户问题。\n\n");
        
        // 添加知识库上下文
        if (relevantKnowledge != null && !relevantKnowledge.isEmpty()) {
            promptBuilder.append("知识库信息：\n");
            for (int i = 0; i < relevantKnowledge.size(); i++) {
                promptBuilder.append((i + 1)).append(". ").append(relevantKnowledge.get(i)).append("\n");
            }
            promptBuilder.append("\n");
        } else {
            promptBuilder.append("知识库信息：暂无相关信息\n\n");
        }
        
        // 添加用户问题
        promptBuilder.append("用户问题：").append(question).append("\n\n");
        
        // 添加回答要求
        promptBuilder.append("请根据知识库信息，用简洁明了的语言回答用户问题。");
        promptBuilder.append("如果知识库中没有相关信息，请如实说明。");
        
        return promptBuilder.toString();
    }

    /**
     * 调用外部LLM接口
     * 使用RestTemplate发送HTTP请求
     * 
     * @param prompt 提示词
     * @return LLM返回的回答内容
     */
    private String callLLM(String prompt) {
        try {
            // 构建请求体
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", llmModel);
            requestBody.put("prompt", prompt);
            requestBody.put("temperature", 0.7);
            requestBody.put("max_tokens", 500);
            
            // 发送POST请求
            String responseJson = restTemplate.postForObject(llmUrl, requestBody, String.class);
            
            // 解析响应
            if (responseJson != null && !responseJson.isEmpty()) {
                JSONObject responseObj = JSON.parseObject(responseJson);
                
                // 尝试多种可能的响应格式
                if (responseObj.containsKey("answer")) {
                    return responseObj.getString("answer");
                } else if (responseObj.containsKey("response")) {
                    return responseObj.getString("response");
                } else if (responseObj.containsKey("content")) {
                    return responseObj.getString("content");
                } else if (responseObj.containsKey("result")) {
                    return responseObj.getString("result");
                } else {
                    // 返回原始响应
                    return responseJson;
                }
            }
            
            return "获取回答失败，请稍后重试。";
            
        } catch (Exception e) {
            // 如果调用外部LLM失败，使用知识库信息直接回复
            // 这种情况下，我们尝试从知识库中提取相关信息作为回答
            List<String> relevantKnowledge = knowledgeBase.searchByKeyword(prompt, MAX_KNOWLEDGE_RESULTS);
            if (!relevantKnowledge.isEmpty()) {
                return String.join("；", relevantKnowledge);
            }
            return "抱歉，暂时无法获取回答。请检查LLM服务是否正常运行。";
        }
    }
}
