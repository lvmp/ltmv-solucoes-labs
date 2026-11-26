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

    // Caminho A (armadilha): FetchType.EAGER global NAO resolve N+1 em JPQL (findAll)
    // e ainda forca carregamento de itens em consultas que nao precisam deles!
    @OneToMany(mappedBy = "order", fetch = FetchType.EAGER, cascade = CascadeType.ALL, orphanRemoval = true)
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
