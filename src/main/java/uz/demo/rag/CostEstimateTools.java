package uz.demo.rag;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class CostEstimateTools {

    private static final Logger log = LoggerFactory.getLogger(CostEstimateTools.class);

    private final BigDecimal concretePricePerM3;
    private final String currency;

    public CostEstimateTools(
            @Value("${construction.estimate.concrete-price-per-m3:125}") BigDecimal concretePricePerM3,
            @Value("${construction.estimate.currency:USD}") String currency) {
        this.concretePricePerM3 = concretePricePerM3;
        this.currency = currency;
    }

    @Tool(description = "Calculate an illustrative concrete material estimate from volume in cubic metres.")
    public String estimateConcreteCost(
            @ToolParam(description = "Concrete volume in cubic metres; must be greater than zero.")
            BigDecimal volumeM3) {
        log.info("Tool call estimateConcreteCost");
        if (volumeM3 == null || volumeM3.signum() <= 0) {
            throw new IllegalArgumentException("volumeM3 must be greater than zero");
        }
        BigDecimal total = concretePricePerM3.multiply(volumeM3).setScale(2, RoundingMode.HALF_UP);
        return volumeM3.stripTrailingZeros().toPlainString() + " m3 x "
                + concretePricePerM3.toPlainString() + " " + currency + "/m3 = "
                + total.toPlainString() + " " + currency
                + " (illustrative material estimate; excludes delivery, tax, and labor)";
    }
}
