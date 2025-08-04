package com.ryan.product.service.impl;

import com.ryan.product.ProductVO;

import com.ryan.service.ProductService;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.stereotype.Service;

@DubboService
@Service
public class ProductServiceImpl implements ProductService {
    @Override
    public ProductVO getProduct(Long productId) {
        return new ProductVO(
                productId,
                "Sample Product",
                "This is a sample product description.",
                99.99
        );
    }
}
