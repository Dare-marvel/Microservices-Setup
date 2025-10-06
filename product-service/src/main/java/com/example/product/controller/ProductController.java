package com.example.product.controller;

import com.example.product.model.Product;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/products")
public class ProductController {

    private final List<Product> catalog = Arrays.asList(
            new Product(1L, "Laptop", 1200.00),
            new Product(2L, "Mouse", 25.50),
            new Product(3L, "Keyboard", 45.00)
    );

    @GetMapping
    public List<Product> all() {
        return catalog;
    }

    @GetMapping("/{id}")
    public Product byId(@PathVariable Long id) {
        return catalog.stream()
                .filter(p -> p.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
    }
}
