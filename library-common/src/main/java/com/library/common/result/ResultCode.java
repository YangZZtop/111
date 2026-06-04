package com.library.common.result;

import lombok.Getter;

@Getter
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未认证"),
    FORBIDDEN(403, "无权限"),
    NOT_FOUND(404, "资源不存在"),
    FLOW_LIMITED(429, "请求过于频繁，请稍后再试"),
    SERVICE_DEGRADED(430, "服务繁忙，已熔断降级"),
    ERROR(500, "系统内部错误"),

    USER_NOT_FOUND(1001, "用户不存在"),
    USER_PASSWORD_ERROR(1002, "用户名或密码错误"),
    USER_ALREADY_EXISTS(1003, "用户名已存在"),

    BOOK_NOT_FOUND(2001, "图书不存在"),
    BOOK_STOCK_NOT_ENOUGH(2002, "图书库存不足"),

    FILE_UPLOAD_ERROR(3001, "文件上传失败"),

    BORROW_DUPLICATED(4001, "该书已借阅，请先归还"),
    BORROW_NOT_FOUND(4002, "借阅记录不存在"),
    BORROW_ALREADY_RETURNED(4003, "已归还，无需重复操作");

    private final int code;
    private final String message;

    ResultCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
