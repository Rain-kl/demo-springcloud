package com.ryan.order.Interceptor;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.stereotype.Component;

@Component
public class FeignInterceptor implements RequestInterceptor {
    @Override
    public void apply(RequestTemplate requestTemplate) {
        System.out.println("FeignInterceptor apply method called");
        requestTemplate.header("token", "xxxxx");
    }
}
