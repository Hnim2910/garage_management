package com.garage.model;

public class ImportItem {
    private String itemId;
    private String transactionId;
    private String partId;
    private int quantity;
    private float unitPrice;
    private float totalAmount;

    // Additional field for display
    private Part part;

    public ImportItem() {
    }

    public ImportItem(String itemId, String transactionId, String partId,
                     int quantity, float unitPrice, float totalAmount) {
        this.itemId = itemId;
        this.transactionId = transactionId;
        this.partId = partId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.totalAmount = totalAmount;
    }

    public String getItemId() {
        return itemId;
    }

    public void setItemId(String itemId) {
        this.itemId = itemId;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public String getPartId() {
        return partId;
    }

    public void setPartId(String partId) {
        this.partId = partId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public float getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(float unitPrice) {
        this.unitPrice = unitPrice;
    }

    public float getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(float totalAmount) {
        this.totalAmount = totalAmount;
    }

    public Part getPart() {
        return part;
    }

    public void setPart(Part part) {
        this.part = part;
    }

    @Override
    public String toString() {
        return "ImportItem{" +
                "itemId='" + itemId + '\'' +
                ", transactionId='" + transactionId + '\'' +
                ", partId='" + partId + '\'' +
                ", quantity=" + quantity +
                ", unitPrice=" + unitPrice +
                ", totalAmount=" + totalAmount +
                '}';
    }
}
