package com.telusko.springdatajpademo.dto;

import com.telusko.springdatajpademo.enums.Status;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductResponseDto {
    private Long id;
    private String productName;
    private String category;
    private String description;
    private Integer stockQuantity;
    private BigDecimal price;
    private Status status;
    private boolean active;
}
