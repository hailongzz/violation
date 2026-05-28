package com.violation;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestTemplate;

/**
 * 银行AI智能体启动类
 * 集成LLM调用和简易RAG本地知识库功能
 */
@SpringBootApplication
public class ViolationApplication {

    public static void main(String[] args) {
        SpringApplication.run(ViolationApplication.class, args);
    }

    /**
     * 配置RestTemplate Bean
     * 用于调用外部LLM HTTP接口
     * 
     * @return RestTemplate实例
     */
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
