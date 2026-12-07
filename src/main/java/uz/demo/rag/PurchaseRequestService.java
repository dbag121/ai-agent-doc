package uz.demo.rag;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import static uz.demo.rag.PurchaseRequest.Status.APPROVED;
import static uz.demo.rag.PurchaseRequest.Status.PENDING_APPROVAL;
import static uz.demo.rag.PurchaseRequest.Status.REJECTED;

@Service
public class PurchaseRequestService {

    private final ConcurrentMap<String, PurchaseRequest> requests = new ConcurrentHashMap<>();

    public PurchaseRequest create(String item, BigDecimal quantity, String unit,
                                  BigDecimal estimatedUnitPrice, String currency, String requestedBy) {
        requireText(item, "item");
        requirePositive(quantity, "quantity");
        requireText(unit, "unit");
        requirePositive(estimatedUnitPrice, "estimatedUnitPrice");
        requireText(currency, "currency");
        requireText(requestedBy, "requestedBy");

        PurchaseRequest request = new PurchaseRequest(
                UUID.randomUUID().toString(), item, quantity, unit, estimatedUnitPrice, currency,
                PENDING_APPROVAL, requestedBy, null, null, Instant.now(), null);
        requests.put(request.id(), request);
        return request;
    }

    public List<PurchaseRequest> list() {
        return requests.values().stream()
                .sorted(Comparator.comparing(PurchaseRequest::createdAt))
                .toList();
    }

    public PurchaseRequest get(String id) {
        PurchaseRequest request = requests.get(id);
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Purchase request not found");
        }
        return request;
    }

    public PurchaseRequest approve(String id, String approvedBy, String note) {
        return decide(id, approvedBy, note, APPROVED);
    }

    public PurchaseRequest reject(String id, String approvedBy, String note) {
        return decide(id, approvedBy, note, REJECTED);
    }

    private PurchaseRequest decide(String id, String decidedBy, String note, PurchaseRequest.Status status) {
        requireText(decidedBy, "decidedBy");
        PurchaseRequest current = get(id);
        if (current.status() != PENDING_APPROVAL) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Purchase request has already been decided");
        }
        PurchaseRequest updated = new PurchaseRequest(
                current.id(), current.item(), current.quantity(), current.unit(),
                current.estimatedUnitPrice(), current.currency(), status, current.requestedBy(),
                decidedBy, note, current.createdAt(), Instant.now());
        if (!requests.replace(id, current, updated)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Purchase request has already been decided");
        }
        return updated;
    }

    private static void requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " is required");
        }
    }

    private static void requirePositive(BigDecimal value, String field) {
        if (value == null || value.signum() <= 0) {
            throw new IllegalArgumentException(field + " must be greater than zero");
        }
    }
}
