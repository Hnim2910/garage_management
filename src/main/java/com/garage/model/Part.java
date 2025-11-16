package com.garage.model;

public class Part {
    private String partId;
    private String partName;
    private String description;
    private float unitPrice;
    private int currentStock;

    public Part() {
    }

    public Part(String partId, String partName, String description, float unitPrice, int currentStock) {
        this.partId = partId;
        this.partName = partName;
        this.description = description;
        this.unitPrice = unitPrice;
        this.currentStock = currentStock;
    }

    public String getPartId() {
        return partId;
    }

    public void setPartId(String partId) {
        this.partId = partId;
    }

    public String getPartName() {
        return partName;
    }

    public void setPartName(String partName) {
        this.partName = partName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public float getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(float unitPrice) {
        this.unitPrice = unitPrice;
    }

    public int getCurrentStock() {
        return currentStock;
    }

    public void setCurrentStock(int currentStock) {
        this.currentStock = currentStock;
    }

    @Override
    public String toString() {
        return "Part{" +
                "partId='" + partId + '\'' +
                ", partName='" + partName + '\'' +
                ", description='" + description + '\'' +
                ", unitPrice=" + unitPrice +
                ", currentStock=" + currentStock +
                '}';
    }
}
