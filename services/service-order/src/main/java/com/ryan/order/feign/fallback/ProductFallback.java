package com.ryan.order.feign.fallback;

import com.ryan.order.feign.ProductFeignClient;
import com.ryan.product.ProductVO;
import org.springframework.stereotype.Component;

@Component
public class ProductFallback implements ProductFeignClient {
    @Override
    public ProductVO getProduct(Long productId) {
        System.out.println("兜底方法被调用，返回默认值");
        return null;
    }
}
