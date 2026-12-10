package uz.demo.rag;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class PurchaseRequestTools {

    private static final Logger log = LoggerFactory.getLogger(PurchaseRequestTools.class);

    private final PurchaseRequestService service;

    public PurchaseRequestTools(PurchaseRequestService service) {
        this.service = service;
    }

    @Tool(description = "Create a purchase request draft for human review. The draft remains pending approval.")
    public PurchaseRequest createPurchaseRequestDraft(
            @ToolParam(description = "Item or material requested.") String item,
            @ToolParam(description = "Requested quantity; must be greater than zero.") BigDecimal quantity,
            @ToolParam(description = "Quantity unit, such as m3.") String unit,
            @ToolParam(description = "Estimated unit price; must be greater than zero.") BigDecimal estimatedUnitPrice,
            @ToolParam(description = "Currency code, such as USD.") String currency) {
        log.info("Tool call createPurchaseRequestDraft");
        PurchaseRequest draft = service.createToolDraft(
                item, quantity, unit, estimatedUnitPrice, currency, "AI assistant");
        log.info("Tool call createPurchaseRequestDraft completed: id={}, status={}",
                draft.id(), draft.status());
        return draft;
    }
}
