package com.xianjin.spm.dashboard.entity;

import java.math.BigDecimal;

public class DashboardMetric {
    private Long countValue;
    private BigDecimal decimalValue;

    public Long getCountValue() { return countValue; }
    public void setCountValue(Long countValue) { this.countValue = countValue; }
    public BigDecimal getDecimalValue() { return decimalValue; }
    public void setDecimalValue(BigDecimal decimalValue) { this.decimalValue = decimalValue; }
}
