package com.example.demo.service;

import com.example.demo.dto.ProductRequest;
import com.example.demo.dto.ProductResponse;
import org.springframework.data.domain.Page;

import java.util.List;

public interface ProductService {

    ProductResponse addProduct(ProductRequest request);

    ProductResponse updateProduct(
            Long id,
            ProductRequest request);

    ProductResponse getProductById(Long id);

    // Pagination & Sorting
    Page<ProductResponse> getAllProducts(
            int page,
            int size,
            String sortBy);

    ProductResponse increaseStock(
            Long id,
            Integer quantity);

    ProductResponse decreaseStock(
            Long id,
            Integer quantity);

    List<ProductResponse> getLowStockProducts();
}