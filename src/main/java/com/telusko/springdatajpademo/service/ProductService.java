package com.telusko.springdatajpademo.service;

import com.telusko.springdatajpademo.dto.ProductRequestDto;
import com.telusko.springdatajpademo.dto.ProductResponseDto;
import com.telusko.springdatajpademo.entities.Product;
import com.telusko.springdatajpademo.enums.Status;
import com.telusko.springdatajpademo.exception.ProductAlreadyExistsException;
import com.telusko.springdatajpademo.exception.ProductNotFoundException;
import com.telusko.springdatajpademo.repositories.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    // ----------------- User + Admin Scoped ------------------------------

    @Cacheable(value = "productList", key = "'all'")
    public List<ProductResponseDto> findAllItems() {
        return productRepository.findAllByActiveTrue()
                .stream()
                .map(this::toDto)
                .toList();
    }

    public ProductResponseDto findProductById(Long productId) {
        log.info("Getting product from DB for id {}", productId);
        Product p = productRepository.findByIdAndActiveTrue(productId)
                .orElseThrow(() -> new ProductNotFoundException("Product not found"));
        return toDto(p);
    }

    public List<ProductResponseDto> findProductByCategory(String category) {
        return productRepository.findByCategoryIgnoreCaseAndActiveTrue(category)
                .stream()
                .map(this::toDto)
                .toList();
    }

    //----------------- Admin Scoped -------------------

    public List<ProductResponseDto> findAllItemsForAdmin() {
        return productRepository.findAll()
                .stream()
                .map(this::toDto)
                .toList();
    }

    @CacheEvict(value = "productList", allEntries = true)
    public ProductResponseDto addNewProduct(ProductRequestDto dto) {
        if (productRepository.existsByProductNameIgnoreCase(dto.getProductName())) {
            throw new ProductAlreadyExistsException("Product with given name already exists");
        }

        Product newProduct = productRepository.save(
                Product.builder()
                        .productName(dto.getProductName())
                        .price(dto.getPrice())
                        .category(dto.getCategory())
                        .description(dto.getDescription())
                        .stock(dto.getStockQuantity())
                        .build()
        );

        return toDto(newProduct);

    }

    @CacheEvict(value = "productList", allEntries = true)
    public ProductResponseDto editProductById(Long productId, ProductRequestDto dto) {
        Product existingProduct = findById(productId);

        if (productRepository.existsByProductNameIgnoreCaseAndIdNot(dto.getProductName(), productId)) {
            throw new ProductAlreadyExistsException("Product with given name already exists");
        }

        existingProduct.setCategory(dto.getCategory());
        existingProduct.setDescription(dto.getDescription());
        existingProduct.setPrice(dto.getPrice());
        existingProduct.setProductName(dto.getProductName());
        existingProduct.setStock(dto.getStockQuantity());
        Product saved = productRepository.save(existingProduct);
        return toDto(saved);
    }

    @CacheEvict(value = "productList", allEntries = true)
    public void deleteProductById(Long productId) {
        Product existingProduct = findById(productId);
        existingProduct.setActive(false);

        productRepository.save(existingProduct);
    }

    @CacheEvict(value = "productList", allEntries = true)
    public ProductResponseDto activateProductById(Long productId) {
        Product existingProduct = findById(productId);
        existingProduct.setActive(true);

        return toDto(productRepository.save(existingProduct));
    }

    private ProductResponseDto toDto(Product product) {
        return ProductResponseDto.builder()
                .id(product.getId())
                .active(product.isActive())
                .category(product.getCategory())
                .description(product.getDescription())
                .productName(product.getProductName())
                .price(product.getPrice())
                .stockQuantity(product.getStock())
                .status(product.getStock() > 0 ? Status.AVAILABLE : Status.OUT_OF_STOCK)
                .build();
    }

    private Product findById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product with given id not found"));
    }

}
