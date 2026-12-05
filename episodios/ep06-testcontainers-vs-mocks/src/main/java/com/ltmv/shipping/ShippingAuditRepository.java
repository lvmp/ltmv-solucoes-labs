package com.ltmv.shipping;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

public interface ShippingAuditRepository extends JpaRepository<ShippingAudit, Long> {

    // CORRIGIDO E VALIDADO NO POSTGRESQL REAL VIA TESTCONTAINERS:
    // CAST(:metadata AS jsonb) + ON CONFLICT (order_code) DO UPDATE
    @Modifying
    @Transactional
    @Query(value = """
        INSERT INTO shipping_audits (order_code, modality, amount, metadata)
        VALUES (:orderCode, :modality, :amount, CAST(:metadata AS jsonb))
        ON CONFLICT (order_code) DO UPDATE
        SET modality = EXCLUDED.modality,
            amount = EXCLUDED.amount,
            metadata = EXCLUDED.metadata
        """, nativeQuery = true)
    void upsertAudit(
        @Param("orderCode") String orderCode,
        @Param("modality") String modality,
        @Param("amount") BigDecimal amount,
        @Param("metadata") String metadata
    );

    @Query(value = """
        SELECT * FROM shipping_audits
        WHERE metadata ->> 'priority' = :priority
        ORDER BY order_code ASC
        """, nativeQuery = true)
    List<ShippingAudit> findByPriority(@Param("priority") String priority);
}
