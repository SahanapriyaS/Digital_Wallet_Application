package org.example.dto;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class SpendRequest {

    @NotNull
    private BigDecimal amount;

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
}