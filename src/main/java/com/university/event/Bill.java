package com.university.event;

import java.util.LinkedHashMap;
import java.util.Map;

public class Bill {
    private final Map<String, Double> breakdown = new LinkedHashMap<>();
    private final double totalBeforeDiscount;
    private final double discountAmount;
    private final double netPayable;

    public Bill(Map<String, Double> breakdown, double totalBeforeDiscount, double discountAmount, double netPayable) {
        this.breakdown.putAll(breakdown);
        this.totalBeforeDiscount = totalBeforeDiscount;
        this.discountAmount = discountAmount;
        this.netPayable = netPayable;
    }

    public Map<String, Double> getBreakdown()      { return breakdown; }
    public double getTotalBeforeDiscount()         { return totalBeforeDiscount; }
    public double getDiscountAmount()              { return discountAmount; }
    public double getNetPayable()                  { return netPayable; }
}
