package com.ryan.product;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ProductVO {

    private Long id;
    private String name;
    private String description;
    private Double price;

}
