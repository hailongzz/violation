package com.violation.utils;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * 通用 API 响应类
 * 包含 code（状态码）和 message（提示信息）
 */
@Data
@NoArgsConstructor  // 无参构造函数（JSON反序列化需要）
@AllArgsConstructor // 全参构造函数（方便创建实例）
public class ApiResponse {
    // 状态码：如 200 表示成功，500 表示错误，可自定义业务码
    private int code;

    // 提示信息：如 "操作成功"、"参数错误" 等
    private String message;

    // -------------- 静态工厂方法（简化创建响应对象）--------------

    /**
     * 返回成功响应（默认码 200 + 消息 "操作成功"）
     */
    public static ApiResponse success() {
        return new ApiResponse(200, "操作成功");
    }

    /**
     * 返回成功响应（自定义消息）
     */
    public static ApiResponse success(String message) {
        return new ApiResponse(200, message);
    }

    /**
     * 返回错误响应（默认码 500 + 消息 "操作失败"）
     */
    public static ApiResponse error() {
        return new ApiResponse(500, "操作失败");
    }

    /**
     * 返回错误响应（自定义状态码和消息）
     */
    public static ApiResponse error(int code, String message) {
        return new ApiResponse(code, message);
    }
}
