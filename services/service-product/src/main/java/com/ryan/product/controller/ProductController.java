package com.ryan.product.controller;

import com.ryan.product.ProductVO;
import com.ryan.product.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ProductController {

    @Autowired
    ProductService productService;

    @GetMapping("/product")
    public ProductVO getProduct(@RequestParam("productId") Long productId) {
        // This method would typically interact with a service to retrieve product
        // details
        // For now, it is just a placeholder
        return productService.getProduct(productId);
    }
}
