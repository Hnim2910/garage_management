package com.garage.dao;

import com.garage.model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ImportTransactionDAO {

    // Create new import transaction
    public boolean createTransaction(ImportTransaction transaction) {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            // Insert transaction
            String sql = "INSERT INTO import_transaction (transaction_id, supplier_id, warehouse_staff_id, import_date, total_amount, status) VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, transaction.getTransactionId());
            stmt.setString(2, transaction.getSupplierId());
            stmt.setString(3, transaction.getWarehouseStaffId());
            stmt.setTimestamp(4, transaction.getImportDate());
            stmt.setFloat(5, transaction.getTotalAmount());
            stmt.setString(6, transaction.getStatus());
            stmt.executeUpdate();
            stmt.close();

            // Insert import items
            String itemSql = "INSERT INTO import_item (item_id, transaction_id, part_id, quantity, unit_price, total_amount) VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement itemStmt = conn.prepareStatement(itemSql);

            PartDAO partDAO = new PartDAO();
            for (ImportItem item : transaction.getImportItems()) {
                itemStmt.setString(1, item.getItemId());
                itemStmt.setString(2, item.getTransactionId());
                itemStmt.setString(3, item.getPartId());
                itemStmt.setInt(4, item.getQuantity());
                itemStmt.setFloat(5, item.getUnitPrice());
                itemStmt.setFloat(6, item.getTotalAmount());
                itemStmt.executeUpdate();

                // Update part stock
                String updateStock = "UPDATE part SET current_stock = current_stock + ? WHERE part_id = ?";
                PreparedStatement updateStmt = conn.prepareStatement(updateStock);
                updateStmt.setInt(1, item.getQuantity());
                updateStmt.setString(2, item.getPartId());
                updateStmt.executeUpdate();
                updateStmt.close();
            }
            itemStmt.close();

            conn.commit();
            return true;
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            e.printStackTrace();
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    // Generate new transaction ID
    public String generateNewTransactionId() {
        String sql = "SELECT transaction_id FROM import_transaction ORDER BY transaction_id DESC LIMIT 1";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                String lastId = rs.getString("transaction_id");
                int num = Integer.parseInt(lastId.substring(3)) + 1;
                return String.format("IMP%03d", num);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "IMP001";
    }

    // Get all import transactions
    public List<ImportTransaction> getAllTransactions() {
        List<ImportTransaction> transactions = new ArrayList<>();
        String sql = "SELECT t.*, s.supplier_name, w.full_name as staff_name " +
                    "FROM import_transaction t " +
                    "LEFT JOIN supplier s ON t.supplier_id = s.supplier_id " +
                    "LEFT JOIN warehouse_staff w ON t.warehouse_staff_id = w.staff_id " +
                    "ORDER BY t.import_date DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                ImportTransaction transaction = new ImportTransaction();
                transaction.setTransactionId(rs.getString("transaction_id"));
                transaction.setSupplierId(rs.getString("supplier_id"));
                transaction.setWarehouseStaffId(rs.getString("warehouse_staff_id"));
                transaction.setImportDate(rs.getTimestamp("import_date"));
                transaction.setTotalAmount(rs.getFloat("total_amount"));
                transaction.setStatus(rs.getString("status"));

                Supplier supplier = new Supplier();
                supplier.setSupplierName(rs.getString("supplier_name"));
                transaction.setSupplier(supplier);

                WarehouseStaff staff = new WarehouseStaff();
                staff.setFullName(rs.getString("staff_name"));
                transaction.setWarehouseStaff(staff);

                transactions.add(transaction);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return transactions;
    }

    // Get transaction by ID with details
    public ImportTransaction getTransactionById(String transactionId) {
        ImportTransaction transaction = null;
        String sql = "SELECT * FROM import_transaction WHERE transaction_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, transactionId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                transaction = new ImportTransaction();
                transaction.setTransactionId(rs.getString("transaction_id"));
                transaction.setSupplierId(rs.getString("supplier_id"));
                transaction.setWarehouseStaffId(rs.getString("warehouse_staff_id"));
                transaction.setImportDate(rs.getTimestamp("import_date"));
                transaction.setTotalAmount(rs.getFloat("total_amount"));
                transaction.setStatus(rs.getString("status"));

                // Get import items
                String itemSql = "SELECT i.*, p.part_name FROM import_item i " +
                               "LEFT JOIN part p ON i.part_id = p.part_id " +
                               "WHERE i.transaction_id = ?";
                PreparedStatement itemStmt = conn.prepareStatement(itemSql);
                itemStmt.setString(1, transactionId);
                ResultSet itemRs = itemStmt.executeQuery();

                while (itemRs.next()) {
                    ImportItem item = new ImportItem();
                    item.setItemId(itemRs.getString("item_id"));
                    item.setTransactionId(itemRs.getString("transaction_id"));
                    item.setPartId(itemRs.getString("part_id"));
                    item.setQuantity(itemRs.getInt("quantity"));
                    item.setUnitPrice(itemRs.getFloat("unit_price"));
                    item.setTotalAmount(itemRs.getFloat("total_amount"));

                    Part part = new Part();
                    part.setPartName(itemRs.getString("part_name"));
                    item.setPart(part);

                    transaction.addImportItem(item);
                }
                itemStmt.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return transaction;
    }

    // Create payment
    public boolean createPayment(ImportPayment payment) {
        String sql = "INSERT INTO import_payment (payment_id, transaction_id, payment_amount, payment_date) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, payment.getPaymentId());
            stmt.setString(2, payment.getTransactionId());
            stmt.setFloat(3, payment.getPaymentAmount());
            stmt.setTimestamp(4, payment.getPaymentDate());

            // Update transaction status
            String updateSql = "UPDATE import_transaction SET status = 'PAID' WHERE transaction_id = ?";
            PreparedStatement updateStmt = conn.prepareStatement(updateSql);
            updateStmt.setString(1, payment.getTransactionId());
            updateStmt.executeUpdate();
            updateStmt.close();

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
