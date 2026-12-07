package uz.demo.rag;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/erp/purchase-requests")
public class PurchaseRequestController {

    private final PurchaseRequestService service;

    public PurchaseRequestController(PurchaseRequestService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PurchaseRequest create(@RequestBody CreateRequest request) {
        return service.create(request.item(), request.quantity(), request.unit(),
                request.estimatedUnitPrice(), request.currency(), request.requestedBy());
    }

    @GetMapping
    public List<PurchaseRequest> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    public PurchaseRequest get(@PathVariable String id) {
        return service.get(id);
    }

    @PostMapping("/{id}/approve")
    public PurchaseRequest approve(@PathVariable String id, @RequestBody Decision request) {
        return service.approve(id, request.decidedBy(), request.note());
    }

    @PostMapping("/{id}/reject")
    public PurchaseRequest reject(@PathVariable String id, @RequestBody Decision request) {
        return service.reject(id, request.decidedBy(), request.note());
    }

    public record CreateRequest(String item, BigDecimal quantity, String unit,
                                BigDecimal estimatedUnitPrice, String currency, String requestedBy) {
    }

    public record Decision(String decidedBy, String note) {
    }
}
