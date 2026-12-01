package com.example.shop.domain;

import jakarta.persistence.*;

@Entity
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private int price;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Category category;

    private boolean best;

    protected Product() {}

    public Product(String name, int price, Category category, boolean best) {
        this.name = name;
        this.price = price;
        this.category = category;
        this.best = best;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public int getPrice() { return price; }
    public Category getCategory() { return category; }
    public boolean isBest() { return best; }
}
