package com.university.event.persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.university.event.Event;
import com.university.event.EventType;

public class EventDAO {
    /**
     * Load all events from the database.
     */
    public List<Event> findAll() throws SQLException {
        List<Event> list = new ArrayList<>();
        String sql = "SELECT id,name,date,venue,type,capacity,baseFee FROM Event";
        try (Connection c = DatabaseHelper.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Event ev = buildEventFromResultSet(rs);
                list.add(ev);
            }
        }
        return list;
    }

    /**
     * Find a single event by its database id.
     * Returns null if not found.
     */
    public Event findById(int id) throws SQLException {
        String sql = "SELECT id,name,date,venue,type,capacity,baseFee FROM Event WHERE id=?";
        try (Connection c = DatabaseHelper.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return buildEventFromResultSet(rs);
                }
            }
        }
        return null;
    }

    /**
     * Insert a new event into the database.
     */
    public void insert(Event e) throws SQLException {
        String sql = "INSERT INTO Event(name,date,venue,type,capacity,baseFee) VALUES(?,?,?,?,?,?)";
        try (Connection c = DatabaseHelper.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            ps.setString(1, e.getName());
            ps.setString(2, e.getDate().toString());
            ps.setString(3, e.getVenue());
            ps.setString(4, e.getType().name());
            ps.setInt(5, e.getCapacity());
            ps.setDouble(6, e.getBaseFee());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) e.setId(rs.getInt(1));
            }
        }
    }

    /**
     * Update an existing event.
     */
    public void update(int id, Event e) throws SQLException {
        String sql = "UPDATE Event SET name=?,date=?,venue=?,type=?,capacity=?,baseFee=? WHERE id=?";
        try (Connection c = DatabaseHelper.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, e.getName());
            ps.setString(2, e.getDate().toString());
            ps.setString(3, e.getVenue());
            ps.setString(4, e.getType().name());
            ps.setInt(5, e.getCapacity());
            ps.setDouble(6, e.getBaseFee());
            ps.setInt(7, id);
            ps.executeUpdate();
        }
    }

    /**
     * Delete an event by id.
     */
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM Event WHERE id=?";
        try (Connection c = DatabaseHelper.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /**
     * Helper: build an Event from the current row of a ResultSet.
     */
    private Event buildEventFromResultSet(ResultSet rs) throws SQLException {
        int dbId = rs.getInt("id");
        String name = rs.getString("name");
        LocalDate date = LocalDate.parse(rs.getString("date"));
        String venue = rs.getString("venue");
        EventType type = EventType.valueOf(rs.getString("type"));
        int capacity = rs.getInt("capacity");
        double baseFee = rs.getDouble("baseFee");

        Event ev = new Event.Builder(name, date, venue, type, capacity)
                       .baseFee(baseFee)
                       .build();
        ev.setId(dbId);
        return ev;
    }
}


