package com.telusko.springdatajpademo.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Request body for creating an order; the user comes from the URL
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateOrderDto {

    @NotBlank(message = "Product Name is mandatory")
    private String productName;
}
