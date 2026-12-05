package com.ltmv.shipping;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "shipping_audits")
public class ShippingAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_code", nullable = false, unique = true)
    private String orderCode;

    @Column(nullable = false)
    private String modality;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, columnDefinition = "jsonb")
    private String metadata;

    protected ShippingAudit() {}

    public ShippingAudit(String orderCode, String modality, BigDecimal amount, String metadata) {
        this.orderCode = orderCode;
        this.modality = modality;
        this.amount = amount;
        this.metadata = metadata;
    }

    public Long getId() { return id; }
    public String getOrderCode() { return orderCode; }
    public String getModality() { return modality; }
    public BigDecimal getAmount() { return amount; }
    public String getMetadata() { return metadata; }
}
