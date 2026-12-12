package com.telusko.springdatajpademo.controller;

import com.telusko.springdatajpademo.dto.ProductRequestDto;
import com.telusko.springdatajpademo.dto.ProductResponseDto;
import com.telusko.springdatajpademo.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService service;

    // ----------------- User + Admin Scoped ------------------------------

    @GetMapping
    public List<ProductResponseDto> findAllProducts() {
        return service.findAllItems();
    }

    @GetMapping("/{productId}")
    public ProductResponseDto findProductById(@PathVariable Long productId) {
        return service.findProductById(productId);
    }

    @GetMapping("/category/{category}")
    public List<ProductResponseDto> findProductByCategory(@PathVariable String category) {
        return service.findProductByCategory(category);
    }

    //----------------- Admin Scoped -------------------

    @GetMapping("/admin")
    public List<ProductResponseDto> findAllProductsForAdmin() {
        return service.findAllItemsForAdmin();
    }

    @PostMapping
    public ResponseEntity<ProductResponseDto> addProduct(@Valid @RequestBody ProductRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.addNewProduct(dto));
    }

    @PutMapping("/{productId}")
    public ProductResponseDto editProductById(@PathVariable Long productId,
                                              @Valid @RequestBody ProductRequestDto dto) {
        return service.editProductById(productId, dto);
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<Void> deleteProductById(@PathVariable Long productId) {
        service.deleteProductById(productId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{productId}/activate")
    public ProductResponseDto activateProductById(@PathVariable Long productId) {
        return service.activateProductById(productId);
    }
}
