package com.university.event;

import java.sql.SQLException;

import com.university.event.persistence.RegistrationDAO;

public class RegistrationService {
    private final RegistrationDAO dao;

    public RegistrationService(RegistrationDAO dao) {
        this.dao = dao;
    }

    /**
     * Persist the registration, then compute the Bill via FeeCalculator.
     */
    public Bill register(Registration reg) {
        try {
            dao.insert(reg);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to persist registration", e);
        }
        return FeeCalculator.calculate(reg);
    }
}



