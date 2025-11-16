package com.garage.dao;

import com.garage.model.WarehouseStaff;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class WarehouseStaffDAO {

    // Get all warehouse staff
    public List<WarehouseStaff> getAllStaff() {
        List<WarehouseStaff> staffList = new ArrayList<>();
        String sql = "SELECT * FROM warehouse_staff ORDER BY full_name";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                WarehouseStaff staff = new WarehouseStaff();
                staff.setStaffId(rs.getString("staff_id"));
                staff.setFullName(rs.getString("full_name"));
                staff.setWarehouseLocation(rs.getString("warehouse_location"));
                staff.setShiftSchedule(rs.getString("shift_schedule"));
                staffList.add(staff);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return staffList;
    }

    // Get staff by ID
    public WarehouseStaff getById(String staffId) {
        String sql = "SELECT * FROM warehouse_staff WHERE staff_id = ?";
        WarehouseStaff staff = null;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, staffId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                staff = new WarehouseStaff();
                staff.setStaffId(rs.getString("staff_id"));
                staff.setFullName(rs.getString("full_name"));
                staff.setWarehouseLocation(rs.getString("warehouse_location"));
                staff.setShiftSchedule(rs.getString("shift_schedule"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return staff;
    }
}
