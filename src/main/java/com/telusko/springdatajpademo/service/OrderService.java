package com.telusko.springdatajpademo.service;

import com.telusko.springdatajpademo.dto.CreateOrderDto;
import com.telusko.springdatajpademo.dto.OrderDto;
import com.telusko.springdatajpademo.dto.UserDto;
import com.telusko.springdatajpademo.entities.Order;
import com.telusko.springdatajpademo.entities.User;
import com.telusko.springdatajpademo.exception.OrderNotFoundException;
import com.telusko.springdatajpademo.repositories.OrderRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserService userService;

    //------------------- User Scoped -----------------------
    public List<OrderDto> getAllOrdersForUser() {
        User u = userService.getLoggedInUser();
        return orderRepository.findByUserId(u.getId())
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public OrderDto addNewOrder(CreateOrderDto dto) {
        User u = userService.getLoggedInUser();

        Order o = new Order();
        o.setProductName(dto.getProductName());
        o.setUser(u);

        Order saved = orderRepository.save(o);

        return toDto(saved);
    }

    public OrderDto getOrderById(Long orderId) {
        User u = userService.getLoggedInUser();
        return toDto(findOrderById(u.getId(), orderId));
    }

    //----------------- Admin Scoped --------------------------

    public List<OrderDto> getAllOrders() {
        return orderRepository.findAll()
                .stream()
                .map(this::toDto)
                .toList();
    }

    public List<OrderDto> getAllOrdersByUserId(Long userId) {
        User u = userService.findUserById(userId);
        return orderRepository.findByUserId(u.getId())
                .stream()
                .map(this::toDto)
                .toList();
    }

    public OrderDto getOrderById(Long userId, Long orderId) {
        userService.findUserById(userId);
        return toDto(findOrderById(userId, orderId));
    }

    public void deleteOrderById(Long orderId) {
        if (!orderRepository.existsById(orderId)) {
            throw new OrderNotFoundException("Order with given id not found");
        }
        orderRepository.deleteById(orderId);
    }

    // Private Methods

    private Order findOrderById(Long userId, Long orderId) {
        return orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new OrderNotFoundException("Order with given id not found for this user"));
    }

    private OrderDto toDto(Order o) {
        User u = o.getUser();
        return new OrderDto(o.getId(), o.getProductName(), new UserDto(u.getId(), u.getName(), u.getEmail()));
    }

}
