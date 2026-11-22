package com.telusko.springdatajpademo.service;

import com.telusko.springdatajpademo.dto.CreateOrderDto;
import com.telusko.springdatajpademo.dto.OrderDto;
import com.telusko.springdatajpademo.entities.Order;
import com.telusko.springdatajpademo.entities.User;
import com.telusko.springdatajpademo.repositories.OrderRepository;
import jakarta.transaction.Transactional;
import org.hibernate.Hibernate;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserService userService;

    public List<OrderDto> getAllOrdersForUser(Long userId) {
        userService.findUserById(userId);
        return orderRepository.findByUserId(userId)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public OrderDto addNewOrder(Long userId, CreateOrderDto dto) {
        User u = userService.findUserById(userId);

        Order o = new Order();
        o.setProductName(dto.getProductName());
        o.setUser(u);

        Order saved = orderRepository.save(o);

        return toDto(saved);
    }

    public OrderDto getOrderById(Long userId, Long orderId) {
        userService.findUserById(userId);
        return toDto(findOrderById(userId, orderId));
    }

    private Order findOrderById(Long userId, Long orderId) {
        return orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order with given id not found for this user"));
    }

    private OrderDto toDto(Order o) {
        // unproxy so Jackson gets the real User, not a lazy Hibernate proxy
        return new OrderDto(o.getId(), o.getProductName(), (User) Hibernate.unproxy(o.getUser()));
    }
}
