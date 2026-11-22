package com.telusko.springdatajpademo.controller;

import com.telusko.springdatajpademo.dto.CreateOrderDto;
import com.telusko.springdatajpademo.dto.OrderDto;
import com.telusko.springdatajpademo.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users/{userId}/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService service;

    @GetMapping
    public List<OrderDto> getAllOrdersForUser(@PathVariable Long userId) {
        return service.getAllOrdersForUser(userId);
    }

    @PostMapping
    public ResponseEntity<OrderDto> addNewOrder(@PathVariable Long userId, @Valid @RequestBody CreateOrderDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.addNewOrder(userId, dto));
    }

    @GetMapping("/{orderId}")
    public OrderDto getOrderById(@PathVariable Long userId, @PathVariable Long orderId) {
        return service.getOrderById(userId, orderId);
    }

}
