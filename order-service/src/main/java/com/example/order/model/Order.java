package com.example.order.model;

public class Order {
    private Long id;
    private Product product;
    private int quantity;
    private double total;

    public Order() {
    }

    public Order(Long id, Product product, int quantity, double total) {
        this.id = id;
        this.product = product;
        this.quantity = quantity;
        this.total = total;
    }

    public Long getId() {
        return id;
    }

    public Order setId(Long id) {
        this.id = id;
        return this;
    }

    public Product getProduct() {
        return product;
    }

    public Order setProduct(Product product) {
        this.product = product;
        return this;
    }

    public int getQuantity() {
        return quantity;
    }

    public Order setQuantity(int quantity) {
        this.quantity = quantity;
        return this;
    }

    public double getTotal() {
        return total;
    }

    public Order setTotal(double total) {
        this.total = total;
        return this;
    }
}
