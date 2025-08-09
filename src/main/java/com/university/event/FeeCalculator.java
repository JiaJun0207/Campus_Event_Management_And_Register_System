package com.university.event;

import java.util.HashMap;
import java.util.Map;

public class FeeCalculator {
    // 提前5天报名可享20%折扣
    private static final double EARLY_BIRD_RATE = 0.20;

    public static Bill calculate(Registration reg) {
        Event e = reg.getEvent();
        double base = e.getBaseFee();
        double servicesTotal = reg.getServices().stream()
                                  .mapToDouble(ServiceOption::getFee)
                                  .sum();
        double beforeDiscount = base + servicesTotal;
        double discount;
        double net;

        // Staff 全免
        if (reg.getParticipant().getRole() == Participant.Role.STAFF) {
            discount = beforeDiscount;
            net = 0.0;
        } else {
            // 普通参与者：提前 5 天享 20% 折扣
            if (reg.getTimestamp().toLocalDate()
                   .isBefore(e.getDate().minusDays(5))) {
                discount = beforeDiscount * EARLY_BIRD_RATE;
            } else {
                discount = 0.0;
            }
            net = beforeDiscount - discount;
        }

        Map<String, Double> breakdown = new HashMap<>();
        breakdown.put("Base Fee", base);
        breakdown.put("Services Total", servicesTotal);
        breakdown.put("Total Before Discount", beforeDiscount);
        breakdown.put("Discount Amount", discount);
        breakdown.put("Net Payable", net);

        return new Bill(breakdown, beforeDiscount, discount, net);
    }
}



