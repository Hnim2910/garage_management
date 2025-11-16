package com.garage.model;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class ImportTransaction {
    private String transactionId;
    private String supplierId;
    private String warehouseStaffId;
    private Timestamp importDate;
    private float totalAmount;
    private String status;

    // Additional fields for display
    private Supplier supplier;
    private WarehouseStaff warehouseStaff;
    private List<ImportItem> importItems;

    public ImportTransaction() {
        this.importItems = new ArrayList<>();
    }

    public ImportTransaction(String transactionId, String supplierId, String warehouseStaffId,
                           Timestamp importDate, float totalAmount, String status) {
        this.transactionId = transactionId;
        this.supplierId = supplierId;
        this.warehouseStaffId = warehouseStaffId;
        this.importDate = importDate;
        this.totalAmount = totalAmount;
        this.status = status;
        this.importItems = new ArrayList<>();
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public String getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(String supplierId) {
        this.supplierId = supplierId;
    }

    public String getWarehouseStaffId() {
        return warehouseStaffId;
    }

    public void setWarehouseStaffId(String warehouseStaffId) {
        this.warehouseStaffId = warehouseStaffId;
    }

    public Timestamp getImportDate() {
        return importDate;
    }

    public void setImportDate(Timestamp importDate) {
        this.importDate = importDate;
    }

    public float getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(float totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Supplier getSupplier() {
        return supplier;
    }

    public void setSupplier(Supplier supplier) {
        this.supplier = supplier;
    }

    public WarehouseStaff getWarehouseStaff() {
        return warehouseStaff;
    }

    public void setWarehouseStaff(WarehouseStaff warehouseStaff) {
        this.warehouseStaff = warehouseStaff;
    }

    public List<ImportItem> getImportItems() {
        return importItems;
    }

    public void setImportItems(List<ImportItem> importItems) {
        this.importItems = importItems;
    }

    public void addImportItem(ImportItem item) {
        this.importItems.add(item);
    }

    @Override
    public String toString() {
        return "ImportTransaction{" +
                "transactionId='" + transactionId + '\'' +
                ", supplierId='" + supplierId + '\'' +
                ", warehouseStaffId='" + warehouseStaffId + '\'' +
                ", importDate=" + importDate +
                ", totalAmount=" + totalAmount +
                ", status='" + status + '\'' +
                '}';
    }
}
