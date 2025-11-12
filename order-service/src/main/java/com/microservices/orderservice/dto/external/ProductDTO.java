package com.microservices.orderservice.dto.external;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductDTO {
    
    private Long id;
    private String name;
    private String description;
    private String category;
    private String size;
    private String colour;
    private BigDecimal price;
    private String photoUrl;
}
