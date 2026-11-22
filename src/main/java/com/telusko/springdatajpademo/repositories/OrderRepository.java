package com.telusko.springdatajpademo.repositories;

import com.telusko.springdatajpademo.entities.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    // SELECT * FROM orders WHERE user_id = ?
    List<Order> findByUserId(Long userId);

    // SELECT * FROM orders WHERE id = ? AND user_id = ?
    Optional<Order> findByIdAndUserId(Long id, Long userId);

    // DELETE FROM orders WHERE user_id = ?
    void deleteByUserId(Long userId);
}
