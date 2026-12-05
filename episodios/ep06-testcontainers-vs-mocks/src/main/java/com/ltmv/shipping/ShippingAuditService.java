package com.ltmv.shipping;

import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.List;

@Service
public class ShippingAuditService {

    private final ShippingAuditRepository repository;

    public ShippingAuditService(ShippingAuditRepository repository) {
        this.repository = repository;
    }

    public String buildMetadataJson(String priority, String carrier) {
        String normalizedPriority = (priority == null || priority.isBlank()) ? "NORMAL" : priority.trim().toUpperCase();
        String normalizedCarrier = (carrier == null || carrier.isBlank()) ? "LTMV_DEFAULT" : carrier.trim().toUpperCase();
        return "{\"priority\":\"" + normalizedPriority + "\",\"carrier\":\"" + normalizedCarrier + "\"}";
    }

    public void recordAudit(String orderCode, String modality, BigDecimal amount, String priority, String carrier) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Valor do frete nao pode ser negativo");
        }
        String metadataJson = buildMetadataJson(priority, carrier);
        repository.upsertAudit(orderCode, modality, amount, metadataJson);
    }

    public List<ShippingAudit> listVipShipments() {
        return repository.findByPriority("VIP");
    }
}
