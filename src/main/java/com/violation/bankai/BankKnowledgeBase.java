package com.violation.bankai;

import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;

/**
 * 银行知识库工具类
 * 使用内存List存储银行相关知识，提供关键词匹配检索功能
 */
@Component
public class BankKnowledgeBase {

    /**
     * 知识库存储，使用List存储银行相关知识条目
     */
    private List<String> knowledgeBase;

    /**
     * 初始化知识库，加载预定义的银行知识
     */
    @PostConstruct
    public void init() {
        knowledgeBase = new ArrayList<>();
        // 银行卡密码重置相关知识
        knowledgeBase.add("银行卡密码重置需要携带本人身份证到柜台办理");
        // 对公账户开户相关知识
        knowledgeBase.add("对公账户开户需要提供营业执照、法人身份证、公章");
        // 信用卡申请相关知识
        knowledgeBase.add("信用卡申请要求申请人年龄满18周岁，有稳定收入");
        // 个人账户转账限额相关知识
        knowledgeBase.add("个人账户单日转账限额默认5万元，可在APP调整");
        // 手机银行密码重置相关知识
        knowledgeBase.add("忘记手机银行登录密码可以在登录页点击忘记密码重置");
        // 银行卡挂失相关知识
        knowledgeBase.add("银行卡挂失可以拨打客服热线或去网点办理");
        // 定期存款提前支取相关知识
        knowledgeBase.add("定期存款提前支取会按活期利率计算利息");
    }

    /**
     * 通过关键词匹配检索知识库
     * 
     * @param question 用户问题
     * @param maxResults 最大返回条数
     * @return 匹配到的知识内容列表
     */
    public List<String> searchByKeyword(String question, int maxResults) {
        List<String> matchedResults = new ArrayList<>();
        
        // 将问题转换为小写，进行不区分大小写的匹配
        String lowerQuestion = question.toLowerCase();
        
        for (String knowledge : knowledgeBase) {
            // 检查知识条目是否包含问题中的关键词
            String lowerKnowledge = knowledge.toLowerCase();
            
            // 判断是否有关键词匹配
            boolean matched = false;
            
            // 将问题按常见分隔符分割为关键词
            String[] keywords = lowerQuestion.split("[，,。.、\\s]+");
            for (String keyword : keywords) {
                if (keyword.length() >= 2 && lowerKnowledge.contains(keyword)) {
                    matched = true;
                    break;
                }
            }
            
            // 如果没有找到关键词匹配，尝试直接包含匹配
            if (!matched && lowerKnowledge.length() >= 4 && lowerQuestion.contains(lowerKnowledge.substring(0, 4))) {
                matched = true;
            }
            
            if (matched) {
                matchedResults.add(knowledge);
                // 达到最大返回条数时停止
                if (matchedResults.size() >= maxResults) {
                    break;
                }
            }
        }
        
        return matchedResults;
    }

    /**
     * 获取所有知识条目（用于调试和管理）
     * 
     * @return 所有知识内容
     */
    public List<String> getAllKnowledge() {
        return new ArrayList<>(knowledgeBase);
    }
}
