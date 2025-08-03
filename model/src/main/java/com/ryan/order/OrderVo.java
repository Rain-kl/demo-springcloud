package com.ryan.order;

import com.ryan.product.ProductVO;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class OrderVo {
    private Long id;
    private Long userId;
    private ProductVO product;
    private Double totalPrice;
}
