package uz.demo.rag;

import java.math.BigDecimal;
import java.time.Instant;

public record PurchaseRequest(
        String id,
        String item,
        BigDecimal quantity,
        String unit,
        BigDecimal estimatedUnitPrice,
        String currency,
        Status status,
        String requestedBy,
        String approvedBy,
        String decisionNote,
        Instant createdAt,
        Instant decidedAt) {

    public enum Status {
        PENDING_APPROVAL,
        APPROVED,
        REJECTED
    }
}
