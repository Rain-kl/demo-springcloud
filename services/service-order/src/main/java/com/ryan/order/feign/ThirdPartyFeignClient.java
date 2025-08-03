package com.ryan.order.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(value = "service-third-party", url = "https://xxxx.com/api")
public interface ThirdPartyFeignClient {

    @PostMapping("/data")
    void getData(
            @RequestHeader("Authorization") String authorizationHeader,
            @RequestParam("param") String param
    );
}
