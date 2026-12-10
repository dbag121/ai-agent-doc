package uz.demo.rag;

import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PurchaseRequestServiceTest {

    private final PurchaseRequestService service = new PurchaseRequestService();

    @Test
    void requestRequiresApprovalBeforeItCanBePostedAsApproved() {
        PurchaseRequest created = service.create(
                "Concrete", new BigDecimal("120"), "m3", new BigDecimal("125"), "USD", "site-manager");

        assertEquals(PurchaseRequest.Status.PENDING_APPROVAL, created.status());

        PurchaseRequest approved = service.approve(created.id(), "reviewer", "Budget confirmed");

        assertEquals(PurchaseRequest.Status.APPROVED, approved.status());
        assertEquals("reviewer", approved.approvedBy());
        assertEquals("Budget confirmed", approved.decisionNote());
        assertThrows(ResponseStatusException.class,
                () -> service.approve(created.id(), "second-reviewer", "Duplicate decision"));
    }

    @Test
    void rejectsInvalidPurchaseQuantities() {
        assertThrows(IllegalArgumentException.class, () -> service.create(
                "Concrete", BigDecimal.ZERO, "m3", new BigDecimal("125"), "USD", "site-manager"));
    }

    @Test
    void deduplicatesToolDraftRetriesWithinTheWindow() {
        PurchaseRequest first = service.createToolDraft(
                "Rebar", new BigDecimal("2.0"), "tonne", new BigDecimal("15"), "USD", "AI assistant");
        PurchaseRequest retry = service.createToolDraft(
                "rebar", new BigDecimal("2"), "TONNE", new BigDecimal("16"), "USD", "AI assistant");

        assertEquals(first.id(), retry.id());
        assertEquals(1, service.list().size());

        PurchaseRequest differentQuantity = service.createToolDraft(
                "Rebar", new BigDecimal("3"), "tonne", new BigDecimal("15"), "USD", "AI assistant");
        assertNotEquals(first.id(), differentQuantity.id());
        assertEquals(2, service.list().size());
    }
}
