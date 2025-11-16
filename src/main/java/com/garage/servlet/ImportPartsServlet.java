package com.garage.servlet;

import com.garage.dao.*;
import com.garage.model.*;
import com.google.gson.Gson;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/warehouse/import-parts")
public class ImportPartsServlet extends HttpServlet {

    private SupplierDAO supplierDAO = new SupplierDAO();
    private PartDAO partDAO = new PartDAO();
    private WarehouseStaffDAO staffDAO = new WarehouseStaffDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        // Load initial data
        List<Supplier> suppliers = supplierDAO.getAllSuppliers();
        List<Part> parts = partDAO.getAllParts();
        List<WarehouseStaff> staffList = staffDAO.getAllStaff();

        request.setAttribute("suppliers", suppliers);
        request.setAttribute("parts", parts);
        request.setAttribute("staffList", staffList);

        request.getRequestDispatcher("/warehouse/import-parts.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        String action = request.getParameter("action");

        if ("searchSupplier".equals(action)) {
            handleSearchSupplier(request, response);
        } else if ("addSupplier".equals(action)) {
            handleAddSupplier(request, response);
        } else if ("searchPart".equals(action)) {
            handleSearchPart(request, response);
        } else if ("getPartsBySupplier".equals(action)) {
            handleGetPartsBySupplier(request, response);
        } else if ("addPart".equals(action)) {
            handleAddPart(request, response);
        } else if ("confirmImport".equals(action)) {
            handleConfirmImport(request, response);
        } else {
            doGet(request, response);
        }
    }

    private void handleSearchSupplier(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String keyword = request.getParameter("supplierKeyword");
        List<Supplier> suppliers = supplierDAO.searchByName(keyword);

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(new Gson().toJson(suppliers));
    }

    private void handleAddSupplier(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String supplierId = supplierDAO.generateNewSupplierId();
        String supplierName = request.getParameter("supplierName");
        String address = request.getParameter("address");
        String phone = request.getParameter("phone");
        String email = request.getParameter("email");

        Supplier supplier = new Supplier(supplierId, supplierName, address, phone, email);
        boolean success = supplierDAO.addSupplier(supplier);

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        if (success) {
            response.getWriter().write(new Gson().toJson(supplier));
        } else {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("{\"error\": \"Failed to add supplier\"}");
        }
    }

    private void handleSearchPart(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String keyword = request.getParameter("partKeyword");
        List<Part> parts = partDAO.searchByName(keyword);

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(new Gson().toJson(parts));
    }

    private void handleGetPartsBySupplier(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String supplierId = request.getParameter("supplierId");

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        if (supplierId != null && !supplierId.isEmpty()) {
            // Get parts from specific supplier with supplier info
            List<Part> parts = partDAO.getPartsBySupplierId(supplierId);

            // Add supplier info to each part in JSON
            StringBuilder json = new StringBuilder("[");
            SupplierDAO supplierDAO = new SupplierDAO();
            Supplier supplier = supplierDAO.getById(supplierId);
            String supplierName = supplier != null ? supplier.getSupplierName() : "";

            for (int i = 0; i < parts.size(); i++) {
                Part part = parts.get(i);
                if (i > 0) json.append(",");
                json.append(String.format(
                    "{\"partId\":\"%s\",\"partName\":\"%s\",\"description\":\"%s\",\"unitPrice\":%f,\"currentStock\":%d,\"supplierId\":\"%s\",\"supplierName\":\"%s\"}",
                    part.getPartId(),
                    part.getPartName().replace("\"", "\\\""),
                    part.getDescription() != null ? part.getDescription().replace("\"", "\\\"") : "",
                    part.getUnitPrice(),
                    part.getCurrentStock(),
                    supplierId,
                    supplierName.replace("\"", "\\\"")
                ));
            }
            json.append("]");
            response.getWriter().write(json.toString());
        } else {
            // Get all parts with their first available supplier
            String sql = "SELECT p.*, sp.supplier_id, s.supplier_name, sp.supplier_price " +
                        "FROM part p " +
                        "LEFT JOIN supplier_part sp ON p.part_id = sp.part_id AND sp.is_available = TRUE " +
                        "LEFT JOIN supplier s ON sp.supplier_id = s.supplier_id " +
                        "ORDER BY p.part_name, sp.supplier_id";

            StringBuilder json = new StringBuilder("[");
            try (java.sql.Connection conn = com.garage.dao.DatabaseConnection.getConnection();
                 java.sql.Statement stmt = conn.createStatement();
                 java.sql.ResultSet rs = stmt.executeQuery(sql)) {

                boolean first = true;
                String lastPartId = "";

                while (rs.next()) {
                    String partId = rs.getString("part_id");

                    // Only take first supplier for each part
                    if (!partId.equals(lastPartId)) {
                        if (!first) json.append(",");
                        first = false;
                        lastPartId = partId;

                        String suppId = rs.getString("supplier_id");
                        String suppName = rs.getString("supplier_name");
                        float price = rs.getFloat("supplier_price");
                        if (price == 0) price = rs.getFloat("unit_price");

                        json.append(String.format(
                            "{\"partId\":\"%s\",\"partName\":\"%s\",\"description\":\"%s\",\"unitPrice\":%f,\"currentStock\":%d,\"supplierId\":\"%s\",\"supplierName\":\"%s\"}",
                            partId,
                            rs.getString("part_name").replace("\"", "\\\""),
                            rs.getString("description") != null ? rs.getString("description").replace("\"", "\\\"") : "",
                            price,
                            rs.getInt("current_stock"),
                            suppId != null ? suppId : "",
                            suppName != null ? suppName.replace("\"", "\\\"") : ""
                        ));
                    }
                }
                json.append("]");
                response.getWriter().write(json.toString());
            } catch (Exception e) {
                e.printStackTrace();
                response.getWriter().write("[]");
            }
        }
    }

    private void handleAddPart(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Auto generate part ID
        String partId = partDAO.generateNewPartId();
        String partName = request.getParameter("partName");
        String description = request.getParameter("description");
        float unitPrice = Float.parseFloat(request.getParameter("unitPrice"));
        String supplierId = request.getParameter("supplierId");

        Part part = new Part(partId, partName, description, unitPrice, 0);
        boolean success = partDAO.addPart(part);

        // Link with supplier if selected
        if (success && supplierId != null && !supplierId.isEmpty()) {
            partDAO.linkPartWithSupplier(partId, supplierId, unitPrice);
        }

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        if (success) {
            response.getWriter().write(new Gson().toJson(part));
        } else {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("{\"error\": \"Failed to add part\"}");
        }
    }

    private void handleConfirmImport(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        try {
            String supplierId = request.getParameter("supplierId");
            String warehouseStaffId = request.getParameter("warehouseStaffId");

            // Parse import items from JSON
            String itemsJson = request.getParameter("items");
            Gson gson = new Gson();
            ImportItem[] items = gson.fromJson(itemsJson, ImportItem[].class);

            // Validate: All parts must belong to the selected supplier
            if (supplierId != null && !supplierId.isEmpty()) {
                List<Part> supplierParts = partDAO.getPartsBySupplierId(supplierId);
                java.util.Set<String> validPartIds = new java.util.HashSet<>();
                for (Part part : supplierParts) {
                    validPartIds.add(part.getPartId());
                }

                // Check each item
                for (ImportItem item : items) {
                    if (!validPartIds.contains(item.getPartId())) {
                        System.out.println("ERROR: Part " + item.getPartId() + " does not belong to supplier " + supplierId);
                        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                        response.setContentType("application/json");
                        response.setCharacterEncoding("UTF-8");
                        response.getWriter().write("{\"error\": \"Part " + item.getPartId() + " does not belong to the selected supplier. Please remove invalid parts.\"}");
                        return;
                    }
                }
            }

            // Calculate total amount
            float totalAmount = 0;
            for (ImportItem item : items) {
                totalAmount += item.getTotalAmount();
            }

            // Create import transaction
            ImportTransactionDAO transactionDAO = new ImportTransactionDAO();
            String transactionId = transactionDAO.generateNewTransactionId();

            ImportTransaction transaction = new ImportTransaction();
            transaction.setTransactionId(transactionId);
            transaction.setSupplierId(supplierId);
            transaction.setWarehouseStaffId(warehouseStaffId);
            transaction.setImportDate(new Timestamp(System.currentTimeMillis()));
            transaction.setTotalAmount(totalAmount);
            transaction.setStatus("PENDING");

            // Generate item IDs unique to this transaction and add to transaction
            int itemCounter = 1;
            for (ImportItem item : items) {
                // Format: IMP001-ITEM001, IMP001-ITEM002, etc.
                item.setItemId(transactionId + "-ITEM" + String.format("%03d", itemCounter++));
                item.setTransactionId(transactionId);
                transaction.addImportItem(item);
            }

            boolean success = transactionDAO.createTransaction(transaction);

            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");

            if (success) {
                // Create simple response with just transactionId
                String jsonResponse = String.format("{\"transactionId\":\"%s\",\"status\":\"success\"}", transactionId);
                System.out.println("DEBUG: Sending success response: " + jsonResponse);
                response.getWriter().write(jsonResponse);
            } else {
                System.out.println("DEBUG: Transaction creation failed for ID: " + transactionId);
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                response.getWriter().write("{\"error\": \"Failed to create import transaction\"}");
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("{\"error\": \"" + e.getMessage() + "\"}");
        }
    }
}
