package com.revpilot.economics;

import com.revpilot.action.Action;
import com.revpilot.action.ActionConfiguration;
import com.revpilot.counterfactual.UpliftEstimate;
import com.revpilot.intake.Opportunity;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;

class EconomicValuationEngineTest {

    private final EconomicValuationEngine engine = new EconomicValuationEngine();

    @Test
    void shouldCalculatePositiveUpliftAndNonDiscountCost() {
        Opportunity opp = new Opportunity("opp-1", "cust-1", Instant.now(), new BigDecimal("100.00"), Collections.emptyMap());
        ActionConfiguration config = new ActionConfiguration(Action.RETRY, new BigDecimal("2.50"), 1, false, null);
        UpliftEstimate uplift = new UpliftEstimate(new BigDecimal("0.10"), new BigDecimal("0.05"), new BigDecimal("0.15"), new BigDecimal("0.30"));

        EconomicEstimate result = engine.calculateEconomicValue(opp, config, uplift);

        // EIR = 100 * 0.10 = 10.00
        assertThat(result.expectedIncrementalRevenue()).isEqualByComparingTo("10.00");
        // Cost = 2.50
        assertThat(result.expectedActionCost()).isEqualByComparingTo("2.50");
        // ENV = 10.00 - 2.50 = 7.50
        assertThat(result.expectedNetValue()).isEqualByComparingTo("7.50");
    }

    @Test
    void shouldCalculateDiscountCost() {
        Opportunity opp = new Opportunity("opp-2", "cust-2", Instant.now(), new BigDecimal("200.00"), Collections.emptyMap());
        // $10 discount
        ActionConfiguration config = new ActionConfiguration(Action.DISCOUNT, BigDecimal.ZERO, 2, true, new BigDecimal("10.00"));
        UpliftEstimate uplift = new UpliftEstimate(new BigDecimal("0.20"), new BigDecimal("0.10"), new BigDecimal("0.30"), new BigDecimal("0.50")); // P(success) = 0.50

        EconomicEstimate result = engine.calculateEconomicValue(opp, config, uplift);

        // EIR = 200 * 0.20 = 40.00
        assertThat(result.expectedIncrementalRevenue()).isEqualByComparingTo("40.00");
        // Cost = 10.00 * 0.50 = 5.00
        assertThat(result.expectedActionCost()).isEqualByComparingTo("5.00");
        // ENV = 40.00 - 5.00 = 35.00
        assertThat(result.expectedNetValue()).isEqualByComparingTo("35.00");
    }

    @Test
    void shouldCalculateNegativeUplift() {
        Opportunity opp = new Opportunity("opp-3", "cust-3", Instant.now(), new BigDecimal("100.00"), Collections.emptyMap());
        ActionConfiguration config = new ActionConfiguration(Action.WHATSAPP, new BigDecimal("0.50"), 1, false, null);
        UpliftEstimate uplift = new UpliftEstimate(new BigDecimal("-0.05"), new BigDecimal("-0.10"), new BigDecimal("0.00"), new BigDecimal("0.10"));

        EconomicEstimate result = engine.calculateEconomicValue(opp, config, uplift);

        // EIR = 100 * -0.05 = -5.00
        assertThat(result.expectedIncrementalRevenue()).isEqualByComparingTo("-5.00");
        // Cost = 0.50
        assertThat(result.expectedActionCost()).isEqualByComparingTo("0.50");
        // ENV = -5.50
        assertThat(result.expectedNetValue()).isEqualByComparingTo("-5.50");
    }

    @Test
    void shouldCalculateZeroUplift() {
        Opportunity opp = new Opportunity("opp-4", "cust-4", Instant.now(), new BigDecimal("100.00"), Collections.emptyMap());
        ActionConfiguration config = new ActionConfiguration(Action.RETRY, new BigDecimal("1.00"), 1, false, null);
        UpliftEstimate uplift = new UpliftEstimate(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, new BigDecimal("0.10"));

        EconomicEstimate result = engine.calculateEconomicValue(opp, config, uplift);

        assertThat(result.expectedIncrementalRevenue()).isEqualByComparingTo("0.00");
        assertThat(result.expectedActionCost()).isEqualByComparingTo("1.00");
        assertThat(result.expectedNetValue()).isEqualByComparingTo("-1.00");
    }
}
