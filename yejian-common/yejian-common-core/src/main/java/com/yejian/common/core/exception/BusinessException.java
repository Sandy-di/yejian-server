package com.yejian.common.core.exception;

import lombok.Getter;

/**
 * 业务异常
 */
@Getter
public class BusinessException extends RuntimeException {

    private final int code;

    public BusinessException(String message) {
        super(message);
        this.code = 500;
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }

    public static BusinessException unauthorized(String message) {
        return new BusinessException(401, message);
    }

    public static BusinessException forbidden(String message) {
        return new BusinessException(403, message);
    }

    public static BadRequest badRequest(String message) {
        return new BadRequest(message);
    }

    public static NotFound notFound(String message) {
        return new NotFound(message);
    }

    /**
     * 400 Bad Request
     */
    public static class BadRequest extends BusinessException {
        public BadRequest(String message) {
            super(400, message);
        }
    }

    /**
     * 404 Not Found
     */
    public static class NotFound extends BusinessException {
        public NotFound(String message) {
            super(404, message);
        }
    }
}
