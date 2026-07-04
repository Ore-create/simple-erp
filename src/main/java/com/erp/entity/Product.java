package com.erp.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Simple example entity so the CRUD layering pattern
 * (Controller -> Service -> Repository) is visible.
 * Swap this out for Ledger, StockItem, etc. as real modules get built.
 */
@Entity
@Table(name = "products")
@Getter
@Setter
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String sku;

    private Double price;

    private Integer quantity;
}
