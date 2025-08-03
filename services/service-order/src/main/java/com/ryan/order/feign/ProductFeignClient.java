package com.ryan.order.feign;

import com.ryan.order.feign.fallback.ProductFallback;
import com.ryan.product.ProductVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(value = "service-product",fallback =  ProductFallback.class)
public interface ProductFeignClient {

    @GetMapping("/product")
    ProductVO getProduct(@RequestParam("productId") Long productId);
}
