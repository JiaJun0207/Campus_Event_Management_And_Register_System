package com.university.event;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import com.university.event.persistence.EventDAO;
import com.university.event.persistence.RegistrationDAO;

public class EventManager {
    private static EventManager instance;
    private final EventDAO          eventDao    = new EventDAO();
    private final RegistrationDAO   regDao      = new RegistrationDAO();
    private final RegistrationService regService;
    private List<Event>             events;
    private List<Registration>      registrations;

    private EventManager() {
        try {
            events = eventDao.findAll();
        } catch (SQLException e) {
            events = new ArrayList<>();
        }
        try {
            registrations = regDao.findAll();
        } catch (SQLException e) {
            registrations = new ArrayList<>();
        }
        // Now we only need to pass the DAO; FeeCalculator lives in FeeCalculator.java
        this.regService = new RegistrationService(regDao);
    }

    public static synchronized EventManager getInstance() {
        if (instance == null) instance = new EventManager();
        return instance;
    }

    public void addEvent(Event e) {
        try {
            eventDao.insert(e);
            events = eventDao.findAll();
        } catch (SQLException ex) {
        }
    }

    public void updateEvent(int idx, Event newData) {
        try {
            int dbId = events.get(idx).getId();
            eventDao.update(dbId, newData);
            events = eventDao.findAll();
        } catch (SQLException ex) {
        }
    }

    public void removeEvent(int idx) {
        try {
            int dbId = events.get(idx).getId();
            eventDao.delete(dbId);
            events = eventDao.findAll();
            // purge any stored regs for that event
            registrations = registrations.stream()
                .filter(r -> r.getEvent().getId() != dbId)
                .collect(Collectors.toList());
        } catch (SQLException ex) {
        }
    }

    public List<Event> getEvents() {
        return events;
    }

    /**
     * Insert the registration and return the Bill.
     */
    public Bill register(Registration r) {
        Bill b = regService.register(r);
        registrations.add(r);
        return b;
    }
    
    public List<Registration> getRegistrationsForEvent(Event e) {
        return registrations.stream()
            .filter(r -> r.getEvent().getId() == e.getId())
            .collect(Collectors.toList());
    }
}



