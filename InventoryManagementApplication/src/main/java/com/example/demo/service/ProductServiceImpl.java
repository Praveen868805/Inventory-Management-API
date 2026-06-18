package com.example.demo.service;

import com.example.demo.dto.ProductRequest;
import com.example.demo.dto.ProductResponse;
import com.example.demo.entity.Product;
import com.example.demo.exception.DuplicateProductException;
import com.example.demo.exception.InsufficientStockException;
import com.example.demo.exception.ProductNotFoundException;
import com.example.demo.repository.ProductRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {
private final ProductRepository repository;

@Override
public ProductResponse addProduct(ProductRequest request) {

    repository.findByName(request.getName())
            .ifPresent(product -> {
                throw new DuplicateProductException(
                        "Product already exists");
            });

    Product product = Product.builder()
            .name(request.getName())
            .category(request.getCategory())
            .price(request.getPrice())
            .quantity(request.getQuantity())
            .build();

    return map(repository.save(product));
}

@Override
public ProductResponse updateProduct(
        Long id,
        ProductRequest request) {

    Product product = repository.findById(id)
            .orElseThrow(() ->
                    new ProductNotFoundException(
                            "Product not found"));

    product.setName(request.getName());
    product.setCategory(request.getCategory());
    product.setPrice(request.getPrice());
    product.setQuantity(request.getQuantity());

    return map(repository.save(product));
}

@Override
public ProductResponse getProductById(Long id) {

    Product product = repository.findById(id)
            .orElseThrow(() ->
                    new ProductNotFoundException(
                            "Product not found"));

    return map(product);
}

@Override
public Page<ProductResponse> getAllProducts(
        int page,
        int size,
        String sortBy) {

    Pageable pageable = PageRequest.of(
            page,
            size,
            Sort.by(sortBy));

    return repository.findAll(pageable)
            .map(this::map);
}

@Override
public ProductResponse increaseStock(
        Long id,
        Integer quantity) {

    Product product = repository.findById(id)
            .orElseThrow(() ->
                    new ProductNotFoundException(
                            "Product not found"));

    product.setQuantity(
            product.getQuantity() + quantity);

    return map(repository.save(product));
}

@Override
public ProductResponse decreaseStock(
        Long id,
        Integer quantity) {

    Product product = repository.findById(id)
            .orElseThrow(() ->
                    new ProductNotFoundException(
                            "Product not found"));

    if (product.getQuantity() < quantity) {
        throw new InsufficientStockException(
                "Stock cannot go below zero");
    }

    product.setQuantity(
            product.getQuantity() - quantity);

    return map(repository.save(product));
}

@Override
public java.util.List<ProductResponse> getLowStockProducts() {

    return repository.findByQuantityLessThan(5)
            .stream()
            .map(this::map)
            .toList();
}

private ProductResponse map(Product product) {

    return ProductResponse.builder()
            .id(product.getId())
            .name(product.getName())
            .category(product.getCategory())
            .price(product.getPrice())
            .quantity(product.getQuantity())
            .build();
}

}
