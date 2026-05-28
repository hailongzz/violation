package com.violation.dto;

public class NotifyUrlRequest {
    // 回调地址参数（与前端传参字段名一致）
    private String notifyUrl;

    // Getter & Setter
    public String getNotifyUrl() {
        return notifyUrl;
    }

    public void setNotifyUrl(String notifyUrl) {
        this.notifyUrl = notifyUrl;
    }
}