package uz.demo.rag;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CostEstimateToolsTest {

    private final CostEstimateTools tools = new CostEstimateTools(new BigDecimal("125"), "USD");

    @Test
    void calculatesIllustrativeConcreteEstimate() {
        assertEquals(
                "120 m3 x 125 USD/m3 = 15000.00 USD (illustrative material estimate; excludes delivery, tax, and labor)",
                tools.estimateConcreteCost(new BigDecimal("120")));
    }

    @Test
    void rejectsNonPositiveVolume() {
        assertThrows(IllegalArgumentException.class,
                () -> tools.estimateConcreteCost(BigDecimal.ZERO));
    }
}
