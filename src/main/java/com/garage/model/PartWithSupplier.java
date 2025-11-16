package com.garage.model;

public class PartWithSupplier {
    private String partId;
    private String partName;
    private String description;
    private float unitPrice;
    private int currentStock;
    private String supplierId;
    private String supplierName;

    public PartWithSupplier() {}

    public PartWithSupplier(Part part, String supplierId, String supplierName) {
        this.partId = part.getPartId();
        this.partName = part.getPartName();
        this.description = part.getDescription();
        this.unitPrice = part.getUnitPrice();
        this.currentStock = part.getCurrentStock();
        this.supplierId = supplierId;
        this.supplierName = supplierName;
    }

    // Getters and Setters
    public String getPartId() { return partId; }
    public void setPartId(String partId) { this.partId = partId; }

    public String getPartName() { return partName; }
    public void setPartName(String partName) { this.partName = partName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public float getUnitPrice() { return unitPrice; }
    public void setUnitPrice(float unitPrice) { this.unitPrice = unitPrice; }

    public int getCurrentStock() { return currentStock; }
    public void setCurrentStock(int currentStock) { this.currentStock = currentStock; }

    public String getSupplierId() { return supplierId; }
    public void setSupplierId(String supplierId) { this.supplierId = supplierId; }

    public String getSupplierName() { return supplierName; }
    public void setSupplierName(String supplierName) { this.supplierName = supplierName; }
}
