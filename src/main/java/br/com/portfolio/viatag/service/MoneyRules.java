package br.com.portfolio.viatag.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class MoneyRules {
    private MoneyRules() { }
    public static BigDecimal positiveAmount(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Valor deve ser maior que zero");
        }
        try {
            return amount.setScale(2, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException ex) {
            throw new IllegalArgumentException("Valor nao pode ter mais de duas casas decimais");
        }
    }
    public static boolean hasEnough(BigDecimal balance, BigDecimal amount) {
        return balance.compareTo(amount) >= 0;
    }
}
