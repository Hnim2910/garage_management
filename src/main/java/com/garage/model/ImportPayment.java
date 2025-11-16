package com.garage.model;

import java.sql.Timestamp;

public class ImportPayment {
    private String paymentId;
    private String transactionId;
    private float paymentAmount;
    private Timestamp paymentDate;

    public ImportPayment() {
    }

    public ImportPayment(String paymentId, String transactionId, float paymentAmount, Timestamp paymentDate) {
        this.paymentId = paymentId;
        this.transactionId = transactionId;
        this.paymentAmount = paymentAmount;
        this.paymentDate = paymentDate;
    }

    public String getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public float getPaymentAmount() {
        return paymentAmount;
    }

    public void setPaymentAmount(float paymentAmount) {
        this.paymentAmount = paymentAmount;
    }

    public Timestamp getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(Timestamp paymentDate) {
        this.paymentDate = paymentDate;
    }

    @Override
    public String toString() {
        return "ImportPayment{" +
                "paymentId='" + paymentId + '\'' +
                ", transactionId='" + transactionId + '\'' +
                ", paymentAmount=" + paymentAmount +
                ", paymentDate=" + paymentDate +
                '}';
    }
}
