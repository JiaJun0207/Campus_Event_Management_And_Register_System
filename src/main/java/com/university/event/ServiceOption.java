package com.university.event;

import java.util.List;

public class ServiceOption {
    private String description;
    private double fee;

    // Jackson 反序列化需要无参构造器
    public ServiceOption() {}

    public ServiceOption(String description, double fee) {
        this.description = description;
        this.fee = fee;
    }
    
    public static List<ServiceOption> getAvailableServices() {
    return List.of(
        new ServiceOption("Catering", 10.0),
        new ServiceOption("Transportation", 5.0)
    );
    }

    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
    }

    public double getFee() {
        return fee;
    }
    public void setFee(double fee) {
        this.fee = fee;
    }
}

