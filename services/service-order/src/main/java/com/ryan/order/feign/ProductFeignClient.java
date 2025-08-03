package com.ryan.order.feign;

import com.ryan.product.ProductVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(value = "service-product")
public interface ProductFeignClient {

    @GetMapping("/product")
    ProductVO getProduct(@RequestParam("productId") Long productId);
}
