package com.ltmv.orders.domain;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String orderCode;

    @Column(nullable = false)
    private String customerName;

    @Column(nullable = false)
    private String status;

    // Regra de Ouro: FetchType.LAZY em todas as associacoes.
    // Controlamos o fetch por consulta (@EntityGraph, JOIN FETCH ou DTO Projection).
    @OneToMany(mappedBy = "order", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();

    protected Order() {}

    public Order(String orderCode, String customerName, String status) {
        this.orderCode = orderCode;
        this.customerName = customerName;
        this.status = status;
    }

    public void addItem(String productName, int quantity, long unitPriceCents) {
        OrderItem item = new OrderItem(this, productName, quantity, unitPriceCents);
        this.items.add(item);
    }

    public Long getId() { return id; }
    public String getOrderCode() { return orderCode; }
    public String getCustomerName() { return customerName; }
    public String getStatus() { return status; }
    public List<OrderItem> getItems() { return items; }
}
