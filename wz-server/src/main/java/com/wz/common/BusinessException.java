package com.wz.common;

public class BusinessException extends RuntimeException {

    private final int code;
    private final String message;

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    @Override
    public String getMessage() {
        return message;
    }

    public static final BusinessException PARAM_ERROR = new BusinessException(400, "参数错误");
    public static final BusinessException NOT_FOUND = new BusinessException(404, "资源不存在");
    public static final BusinessException STOCK_INSUFFICIENT = new BusinessException(400, "库存不足");
    public static final BusinessException UNAUTHORIZED = new BusinessException(401, "未授权");
    public static final BusinessException FORBIDDEN = new BusinessException(403, "禁止访问");
}
