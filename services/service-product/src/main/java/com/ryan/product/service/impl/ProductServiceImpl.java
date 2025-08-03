package com.ryan.product.service.impl;

import com.ryan.product.ProductVO;
import com.ryan.product.service.ProductService;
import org.springframework.stereotype.Service;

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
