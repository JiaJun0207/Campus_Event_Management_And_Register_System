package com.university.event;

import java.time.LocalDate;

public class Event {
    // 新增：数据库自增主键
    private int id;

    private final String name;
    private final LocalDate date;
    private final String venue;
    private final EventType type;
    private final int capacity;
    private final double baseFee;

    private Event(Builder b) {
        this.name     = b.name;
        this.date     = b.date;
        this.venue    = b.venue;
        this.type     = b.type;
        this.capacity = b.capacity;
        this.baseFee  = b.baseFee;
    }

    // 新增 setter/getter
    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getVenue() {
        return venue;
    }

    public EventType getType() {
        return type;
    }

    public int getCapacity() {
        return capacity;
    }

    public double getBaseFee() {
        return baseFee;
    }

    /** Builder 用于构造 Event 实例 */
    public static class Builder {
        private final String name;
        private final LocalDate date;
        private final String venue;
        private final EventType type;
        private final int capacity;
        private double baseFee = 0.0;

        public Builder(String name, LocalDate date,
                       String venue, EventType type,
                       int capacity) {
            this.name     = name;
            this.date     = date;
            this.venue    = venue;
            this.type     = type;
            this.capacity = capacity;
        }

        public Builder baseFee(double fee) {
            this.baseFee = fee;
            return this;
        }

        public Event build() {
            return new Event(this);
        }
    }
}

