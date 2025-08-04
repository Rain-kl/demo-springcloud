package com.ryan.common;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class R {
    private Integer code; // 响应状态码
    private String msg; // 响应消息
    private Object data; // 响应数据

    public static R ok(){
        return new R(200, "Success", null);
    }

    public static R ok(Object data){
        return new R(200, "Success", data);
    }

    public static R error(String msg){
        return new R(500, msg, null);
    }

    public static R error(Integer code, String msg){
        return new R(code, msg, null);
    }

    public static R error(Integer code, String msg, Object data){
        return new R(code, msg, data);
    }

    @Override
    public String toString() {
        return "R{" +
                "code=" + code +
                ", msg='" + msg + '\'' +
                ", data=" + data +
                '}';
    }
}
