package com.telusko.springdatajpademo.dto;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderDto {
    private Long id;
    private Long productId;
    private String productName;
    private Integer quantity;
    private BigDecimal priceAtPurchase;   // unit price when the order was placed
    private BigDecimal totalPrice;        // priceAtPurchase * quantity
    private UserDto userDto;
}
