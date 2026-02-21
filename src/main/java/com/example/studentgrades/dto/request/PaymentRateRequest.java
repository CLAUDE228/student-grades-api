package com.example.studentgrades.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class PaymentRateRequest {

    @NotNull
    @Min(0)
    @Max(100)
    private Integer paymentRate;

    public Integer getPaymentRate() {
        return paymentRate;
    }

    public void setPaymentRate(Integer paymentRate) {
        this.paymentRate = paymentRate;
    }
}
