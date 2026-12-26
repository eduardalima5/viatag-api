package br.com.portfolio.viatag.service;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

class MoneyRulesTest {
    @Test void acceptedAmountHasTwoDecimals() {
        assertEquals(new BigDecimal("12.50"), MoneyRules.positiveAmount(new BigDecimal("12.5")));
    }
    @Test void zeroAndNegativeAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> MoneyRules.positiveAmount(BigDecimal.ZERO));
        assertThrows(IllegalArgumentException.class, () -> MoneyRules.positiveAmount(new BigDecimal("-1")));
    }
    @Test void fractionalCentsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> MoneyRules.positiveAmount(new BigDecimal("1.239")));
    }
    @Test void balanceMustCoverCharge() {
        assertTrue(MoneyRules.hasEnough(new BigDecimal("12.50"), new BigDecimal("12.50")));
        assertFalse(MoneyRules.hasEnough(new BigDecimal("12.49"), new BigDecimal("12.50")));
    }
}
