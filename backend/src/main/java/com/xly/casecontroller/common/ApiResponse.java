package com.xly.casecontroller.common;

/**
 * 通用返回包装，统一接口返回结构与错误码。
 */
public class ApiResponse<T> {

    private int code;
    private String message;
    private T data;

    public ApiResponse() {
    }

    /**
     * 构造完整返回对象，用于控制返回码与消息。
     */
    public ApiResponse(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    /**
     * 构造成功返回，业务数据放入 data。
     */
    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(0, "OK", data);
    }

    /**
     * 构造失败返回，仅返回错误消息。
     */
    public static <T> ApiResponse<T> error(String message) {
        return new ApiResponse<>(-1, message, null);
    }

    /**
     * 获取返回码。
     */
    public int getCode() {
        return code;
    }

    /**
     * 设置返回码。
     */
    public void setCode(int code) {
        this.code = code;
    }

    /**
     * 获取返回消息。
     */
    public String getMessage() {
        return message;
    }

    /**
     * 设置返回消息。
     */
    public void setMessage(String message) {
        this.message = message;
    }

    /**
     * 获取返回数据。
     */
    public T getData() {
        return data;
    }

    /**
     * 设置返回数据。
     */
    public void setData(T data) {
        this.data = data;
    }
}
