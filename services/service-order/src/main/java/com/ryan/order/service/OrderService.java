package com.ryan.order.service;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.alibaba.csp.sentinel.slots.block.BlockException;
import com.ryan.order.OrderVo;
import com.ryan.product.ProductVO;
import com.ryan.service.ProductService;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.stereotype.Service;

@Service
public class OrderService {

    @DubboReference
    ProductService productService;

    @SentinelResource(value = "createOrderAnnotation", blockHandler = "createOrderBlockHandler")
    public OrderVo createOrderAnnotation(Long productId) {
        // This method would typically handle order creation logic
        // For now, it is just a placeholder
        ProductVO forObject=productService.getProduct(productId);
        return new OrderVo(1L, 123L, forObject, 99.99);
    }

    public OrderVo createOrderBlockHandler(Long productId, BlockException e) {
        return new OrderVo(null, null, null, 0.0);

    }

    public OrderVo createOrderFallback(Long productId, Throwable e) {
        return new OrderVo(null, null, null, 0.0);
    }

}
