package com.ryan.product;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.io.Serializable;

@Data
@AllArgsConstructor
public class ProductVO implements Serializable {

    private Long id;
    private String name;
    private String description;
    private Double price;

}
