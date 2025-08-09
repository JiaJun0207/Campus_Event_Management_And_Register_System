package com.university.event.persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.university.event.Event;
import com.university.event.Participant;
import com.university.event.Registration;
import com.university.event.ServiceOption;

public class RegistrationDAO {
    private final EventDAO eventDao = new EventDAO();
    private final ObjectMapper mapper = new ObjectMapper();

    /**
     * Insert a new registration (status 默认 "Active") 并返回新生成的主键。
     */
    public int insert(Registration r) throws SQLException {
        String sql = "INSERT INTO Registration(" +
                     " eventId, participantId, participantName, role, services, timestamp, status" +
                     ") VALUES(?,?,?,?,?,?,?)";
        try (Connection c = DatabaseHelper.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, r.getEvent().getId());
            ps.setString(2, r.getParticipant().getId());
            ps.setString(3, r.getParticipant().getName());
            ps.setString(4, r.getParticipant().getRole().name());
            ps.setString(5, mapper.writeValueAsString(r.getServices()));
            ps.setString(6, r.getTimestamp().toString());
            ps.setString(7, r.getStatus());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                return rs.next() ? rs.getInt(1) : -1;
            }
        } catch (Exception ex) {
            throw new SQLException(ex);
        }
    }

    /**
     * 查询所有 registration 并反序列化服务列表、恢复 status 和 id。
     */
    public List<Registration> findAll() throws SQLException {
        List<Registration> list = new ArrayList<>();
        String sql = "SELECT id,eventId,participantId,participantName,role,services,timestamp,status "
                   + "FROM Registration";
        try (Connection c = DatabaseHelper.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int    regId     = rs.getInt("id");
                int    eventId   = rs.getInt("eventId");
                String pid       = rs.getString("participantId");
                String pname     = rs.getString("participantName");
                Participant.Role role = Participant.Role.valueOf(rs.getString("role"));
                LocalDateTime ts = LocalDateTime.parse(rs.getString("timestamp"));
                String status    = rs.getString("status");

                // 反序列化整个 ServiceOption 列表（包含 fee）
                List<ServiceOption> services = mapper.readValue(
                    rs.getString("services"),
                    mapper.getTypeFactory()
                          .constructCollectionType(List.class, ServiceOption.class)
                );

                Event ev = eventDao.findById(eventId);
                if (ev != null) {
                    Registration r = new Registration(
                        regId,
                        new Participant(pid, pname, role),
                        ev,
                        services,
                        ts,
                        status
                    );
                    list.add(r);
                }
            }
        } catch (Exception ex) {
            throw new SQLException(ex);
        }
        return list;
    }

    /**
     * 仅根据 registration 主键更新 status。
     */
    public void updateStatusById(int regId, String newStatus) throws SQLException {
        String sql = "UPDATE Registration SET status=? WHERE id=?";
        try (Connection c = DatabaseHelper.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, newStatus);
            ps.setInt(2, regId);
            ps.executeUpdate();
        }
    }
}









