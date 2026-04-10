package com.yejian.common.core.result;

import lombok.Data;

import java.io.Serializable;

/**
 * 统一响应封装
 */
@Data
public class R<T> implements Serializable {

    private int code;
    private String msg;
    private T data;

    private R() {}

    public static <T> R<T> ok() {
        return ok(null);
    }

    public static <T> R<T> ok(T data) {
        R<T> r = new R<>();
        r.setCode(200);
        r.setMsg("success");
        r.setData(data);
        return r;
    }

    public static <T> R<T> fail(String msg) {
        return fail(500, msg);
    }

    public static <T> R<T> fail(int code, String msg) {
        R<T> r = new R<>();
        r.setCode(code);
        r.setMsg(msg);
        return r;
    }

    public static <T> R<T> unauthorized(String msg) {
        return fail(401, msg);
    }

    public static <T> R<T> forbidden(String msg) {
        return fail(403, msg);
    }

    public static <T> R<T> badRequest(String msg) {
        return fail(400, msg);
    }
}
