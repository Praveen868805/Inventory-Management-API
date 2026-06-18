package com.example.demo.repository;

import com.example.demo.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    // Check duplicate product name
    Optional<Product> findByName(String name);

    // Low stock products
    List<Product> findByQuantityLessThan(int quantity);

    // Pagination & Sorting
    Page<Product> findAll(Pageable pageable);

    // JPQL Query
    @Query("""
           SELECT p
           FROM Product p
           WHERE p.category = :category
           """)
    List<Product> findByCategory(@Param("category") String category);

    // Native Query (Optional Bonus)
    @Query(
        value = "SELECT * FROM products WHERE quantity < 5",
        nativeQuery = true
    )
    List<Product> getLowStockProducts();
}