package com.example.order.controller;

import com.example.order.model.Order;
import com.example.order.model.Product;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final RestTemplate restTemplate;

    public OrderController(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @GetMapping("/{productId}")
    public Order createOrder(@PathVariable Long productId,
                             @RequestParam(name = "qty", defaultValue = "1") int qty) {
        Product product = restTemplate.getForObject(
                "http://product-service/products/{id}",
                Product.class,
                productId
        );
        double total = (product != null ? product.getPrice() : 0.0) * qty;
        return new Order(1L, product, qty, total);
    }
}
