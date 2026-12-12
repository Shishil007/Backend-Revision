package com.telusko.springdatajpademo.service;

import com.telusko.springdatajpademo.dto.CreateOrderDto;
import com.telusko.springdatajpademo.dto.OrderDto;
import com.telusko.springdatajpademo.dto.UserDto;
import com.telusko.springdatajpademo.entities.Order;
import com.telusko.springdatajpademo.entities.Product;
import com.telusko.springdatajpademo.entities.User;
import com.telusko.springdatajpademo.exception.InsufficientStockException;
import com.telusko.springdatajpademo.exception.OrderNotFoundException;
import com.telusko.springdatajpademo.exception.ProductNotFoundException;
import com.telusko.springdatajpademo.repositories.OrderRepository;
import com.telusko.springdatajpademo.repositories.ProductRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserService userService;
    private final ProductRepository productRepository;

    //------------------- User Scoped -----------------------
    public List<OrderDto> getAllOrdersForUser() {
        User u = userService.getLoggedInUser();
        return orderRepository.findByUserId(u.getId())
                .stream()
                .map(this::toDto)
                .toList();
    }

    // all-or-nothing: if saving the order fails, the stock change is rolled back too
    @Transactional
    @CacheEvict(value = "productList", allEntries = true)   // stock changed
    public OrderDto addNewOrder(CreateOrderDto dto) {
        User u = userService.getLoggedInUser();

        // only active (not deactivated) products can be ordered
        Product product = productRepository.findByIdAndActiveTrue(dto.getProductId())
                .orElseThrow(() -> new ProductNotFoundException("Product with given id not found"));

        if (product.getStock() < dto.getQuantity()) {
            throw new InsufficientStockException("Only " + product.getStock() + " left in stock");
        }
        product.setStock(product.getStock() - dto.getQuantity());

        Order o = new Order();
        o.setProduct(product);
        o.setQuantity(dto.getQuantity());
        o.setPriceAtPurchase(product.getPrice());   // snapshot: later price changes do not affect this order
        o.setUser(u);

        return toDto(orderRepository.save(o));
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
        Product p = o.getProduct();
        return OrderDto.builder()
                .id(o.getId())
                .productId(p.getId())
                .productName(p.getProductName())
                .quantity(o.getQuantity())
                .priceAtPurchase(o.getPriceAtPurchase())
                .totalPrice(o.getPriceAtPurchase().multiply(BigDecimal.valueOf(o.getQuantity())))
                .userDto(new UserDto(u.getId(), u.getName(), u.getEmail()))
                .build();
    }

}
