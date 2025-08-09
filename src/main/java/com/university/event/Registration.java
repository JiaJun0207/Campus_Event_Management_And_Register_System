package com.university.event;

import java.time.LocalDateTime;
import java.util.List;

public class Registration {
    private int id;
    private final Participant participant;
    private final Event event;
    private final List<ServiceOption> services;
    private final LocalDateTime timestamp;
    private String status;

    /**
     * 用于 DAO 反序列化时恢复所有字段（包括 id、timestamp、status）
     */
    public Registration(int id,
                        Participant participant,
                        Event event,
                        List<ServiceOption> services,
                        LocalDateTime timestamp,
                        String status) {
        this.id = id;
        this.participant = participant;
        this.event = event;
        this.services = services;
        this.timestamp = timestamp;
        this.status = status;
    }

    /**
     * 用于 UI 新建报名：自动生成 timestamp，默认 status = "Active"
     */
    public Registration(Participant participant,
                        Event event,
                        List<ServiceOption> services) {
        this.participant = participant;
        this.event = event;
        this.services = services;
        this.timestamp = LocalDateTime.now();
        this.status = "Active";
    }

    // ======== getters & setters ========

    public int getId() {
        return id;
    }

    public Participant getParticipant() {
        return participant;
    }

    public Event getEvent() {
        return event;
    }

    public List<ServiceOption> getServices() {
        return services;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getStatus() {
        return status;
    }

    /**
     * 允许 DAO updateStatusById(...) 之后修改状态
     */
    public void setStatus(String status) {
        this.status = status;
    }
}



