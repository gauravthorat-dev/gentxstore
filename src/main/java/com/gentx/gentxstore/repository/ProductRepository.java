package com.gentx.gentxstore.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gentx.gentxstore.model.Product;

// import com.gentx.gentxstore.model.Product;
// import org.springframework.data.domain.Example;
// import org.springframework.data.jpa.repository.JpaRepository;
// import org.springframework.data.repository.query.FluentQuery;

// import java.util.List;
// import java.util.function.Function;

// public interface ProductRepository extends JpaRepository<Product,Integer> {

//     List<Product> findByIsActiveTrue();

//     List<Product> findByCategory(String category);

// }

public interface ProductRepository extends JpaRepository<Product, Integer> {
    List<Product> findByIsActiveTrue(); // Get all active products
    List<Product> findByCategoryAndIsActiveTrue(String category); // Get active products by category
}
