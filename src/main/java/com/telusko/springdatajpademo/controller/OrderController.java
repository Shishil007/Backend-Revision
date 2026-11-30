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
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService service;

    //-------------------User Scoped------------------------

    @GetMapping("/my")
    public List<OrderDto> getAllOrdersForUser() {
        return service.getAllOrdersForUser();
    }

    @PostMapping
    public ResponseEntity<OrderDto> addNewOrder(@Valid @RequestBody CreateOrderDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.addNewOrder(dto));
    }

    @GetMapping("/my/{orderId}")
    public OrderDto getOrderById(@PathVariable Long orderId) {
        return service.getOrderById(orderId);
    }
    //----------------- Admin Scoped ------------------------

    @GetMapping()
    public List<OrderDto> getAllOrders() {
        return service.getAllOrders();
    }

    @GetMapping("/user/{userId}")
    public List<OrderDto> getAllOrdersByUserId(@PathVariable Long userId) {
        return service.getAllOrdersByUserId(userId);
    }

    @GetMapping("/user/{userId}/{orderId}")
    public OrderDto getOrderById(@PathVariable Long userId, @PathVariable Long orderId) {
        return service.getOrderById(userId, orderId);
    }

    @DeleteMapping("/{orderId}")
    public ResponseEntity<Void> deleteOrderById(@PathVariable Long orderId) {
        service.deleteOrderById(orderId);
        return ResponseEntity.noContent().build();
    }

}
