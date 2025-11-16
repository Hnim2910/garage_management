package com.garage.dao;

import com.garage.model.Part;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PartDAO {

    // Search parts by name
    public List<Part> searchByName(String keyword) {
        List<Part> parts = new ArrayList<>();
        String sql = "SELECT * FROM part WHERE part_name LIKE ? ORDER BY part_name";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, "%" + keyword + "%");
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Part part = new Part();
                part.setPartId(rs.getString("part_id"));
                part.setPartName(rs.getString("part_name"));
                part.setDescription(rs.getString("description"));
                part.setUnitPrice(rs.getFloat("unit_price"));
                part.setCurrentStock(rs.getInt("current_stock"));
                parts.add(part);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return parts;
    }

    // Get part by ID
    public Part getById(String partId) {
        String sql = "SELECT * FROM part WHERE part_id = ?";
        Part part = null;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, partId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                part = new Part();
                part.setPartId(rs.getString("part_id"));
                part.setPartName(rs.getString("part_name"));
                part.setDescription(rs.getString("description"));
                part.setUnitPrice(rs.getFloat("unit_price"));
                part.setCurrentStock(rs.getInt("current_stock"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return part;
    }

    // Get all parts
    public List<Part> getAllParts() {
        List<Part> parts = new ArrayList<>();
        String sql = "SELECT * FROM part ORDER BY part_name";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Part part = new Part();
                part.setPartId(rs.getString("part_id"));
                part.setPartName(rs.getString("part_name"));
                part.setDescription(rs.getString("description"));
                part.setUnitPrice(rs.getFloat("unit_price"));
                part.setCurrentStock(rs.getInt("current_stock"));
                parts.add(part);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return parts;
    }

    // Add new part
    public boolean addPart(Part part) {
        String sql = "INSERT INTO part (part_id, part_name, description, unit_price, current_stock) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, part.getPartId());
            stmt.setString(2, part.getPartName());
            stmt.setString(3, part.getDescription());
            stmt.setFloat(4, part.getUnitPrice());
            stmt.setInt(5, part.getCurrentStock());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Update part stock
    public boolean updateStock(String partId, int quantity) {
        String sql = "UPDATE part SET current_stock = current_stock + ? WHERE part_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, quantity);
            stmt.setString(2, partId);

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Generate new part ID
    public String generateNewPartId() {
        String sql = "SELECT part_id FROM part ORDER BY part_id DESC LIMIT 1";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                String lastId = rs.getString("part_id");
                int num = Integer.parseInt(lastId.substring(2)) + 1;
                return String.format("PT%03d", num);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "PT001";
    }

    // Link part with supplier
    public boolean linkPartWithSupplier(String partId, String supplierId, float supplierPrice) {
        String sql = "INSERT INTO supplier_part (supplier_id, part_id, supplier_price, is_available) VALUES (?, ?, ?, TRUE)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, supplierId);
            stmt.setString(2, partId);
            stmt.setFloat(3, supplierPrice);

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Get parts by supplier
    public List<Part> getPartsBySupplierId(String supplierId) {
        List<Part> parts = new ArrayList<>();
        String sql = "SELECT p.*, sp.supplier_price, sp.supplier_id, s.supplier_name " +
                    "FROM part p " +
                    "INNER JOIN supplier_part sp ON p.part_id = sp.part_id " +
                    "INNER JOIN supplier s ON sp.supplier_id = s.supplier_id " +
                    "WHERE sp.supplier_id = ? AND sp.is_available = TRUE " +
                    "ORDER BY p.part_name";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, supplierId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Part part = new Part();
                part.setPartId(rs.getString("part_id"));
                part.setPartName(rs.getString("part_name"));
                part.setDescription(rs.getString("description"));
                // Use supplier price if available, otherwise use standard price
                float supplierPrice = rs.getFloat("supplier_price");
                part.setUnitPrice(supplierPrice > 0 ? supplierPrice : rs.getFloat("unit_price"));
                part.setCurrentStock(rs.getInt("current_stock"));
                parts.add(part);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return parts;
    }

    // Get all parts with their primary/first supplier info
    public List<Part> getAllPartsWithSupplier() {
        List<Part> parts = new ArrayList<>();
        String sql = "SELECT DISTINCT p.*, " +
                    "(SELECT sp.supplier_id FROM supplier_part sp WHERE sp.part_id = p.part_id AND sp.is_available = TRUE LIMIT 1) as supplier_id, " +
                    "(SELECT s.supplier_name FROM supplier_part sp JOIN supplier s ON sp.supplier_id = s.supplier_id WHERE sp.part_id = p.part_id AND sp.is_available = TRUE LIMIT 1) as supplier_name, " +
                    "(SELECT sp.supplier_price FROM supplier_part sp WHERE sp.part_id = p.part_id AND sp.is_available = TRUE LIMIT 1) as supplier_price " +
                    "FROM part p " +
                    "ORDER BY p.part_name";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Part part = new Part();
                part.setPartId(rs.getString("part_id"));
                part.setPartName(rs.getString("part_name"));
                part.setDescription(rs.getString("description"));

                // Use supplier price if available, otherwise use standard price
                float supplierPrice = rs.getFloat("supplier_price");
                part.setUnitPrice(supplierPrice > 0 ? supplierPrice : rs.getFloat("unit_price"));
                part.setCurrentStock(rs.getInt("current_stock"));
                parts.add(part);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return parts;
    }
}
