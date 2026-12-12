package com.telusko.springdatajpademo.repositories;

import com.telusko.springdatajpademo.entities.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByCategoryIgnoreCaseAndActiveTrue(String category);
    List<Product> findAllByActiveTrue();
    Optional<Product> findByIdAndActiveTrue(Long id);

    // duplicate-name checks: on create any product counts, on update every product except this one
    boolean existsByProductNameIgnoreCase(String productName);
    boolean existsByProductNameIgnoreCaseAndIdNot(String productName, Long id);
}
