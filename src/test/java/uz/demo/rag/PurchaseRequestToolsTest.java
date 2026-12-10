package uz.demo.rag;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PurchaseRequestToolsTest {

    @Test
    void createsPendingDraftForHumanApproval() {
        PurchaseRequestService service = new PurchaseRequestService();
        PurchaseRequestTools tools = new PurchaseRequestTools(service);

        PurchaseRequest draft = tools.createPurchaseRequestDraft(
                "Concrete", new BigDecimal("120"), "m3", new BigDecimal("125"), "USD");
        PurchaseRequest retry = tools.createPurchaseRequestDraft(
                "Concrete", new BigDecimal("120.0"), "m3", new BigDecimal("125"), "USD");

        assertEquals(PurchaseRequest.Status.PENDING_APPROVAL, draft.status());
        assertEquals("AI assistant", draft.requestedBy());
        assertEquals("Concrete", draft.item());
        assertEquals(draft.id(), retry.id());
        assertEquals(1, service.list().size());
    }
}
