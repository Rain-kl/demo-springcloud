package com.ryan.order.config;

import feign.Retryer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FeignConfig {

    /*
     * Feign的重试配置
     */
    @Bean
    Retryer feignRetryer() {
        return new Retryer.Default(1000, 1000, 1000);
    }
}
