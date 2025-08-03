package com.ryan.order.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@ConfigurationProperties("order")
@Component
@Data
public class OrderProperties {

    private String timeout;

}
