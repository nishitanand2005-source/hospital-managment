package com.example.hospital.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Billing entity representing patient invoices and payments.
 * Supports itemized billing with tax calculation.
 */
public class Billing {
    private Integer billingId;
    private Integer patientId;
    private Integer appointmentId;
    private String invoiceNumber;
    private LocalDate billingDate;
    private BigDecimal subtotal;
    private BigDecimal taxAmount;
    private BigDecimal totalAmount;
    private BigDecimal amountPaid;
    private BigDecimal balanceDue;
    private BillingStatus status;
    private PaymentMethod paymentMethod;
    private String description;
    private String itemsJson; // JSON array of billing items
    private Integer createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // For joined queries
    private String patientName;

    public enum BillingStatus {
        PENDING, PARTIALLY_PAID, PAID, OVERDUE, CANCELLED
    }

    public enum PaymentMethod {
        CASH, CREDIT_CARD, DEBIT_CARD, INSURANCE, UPI, NET_BANKING, OTHER
    }

    public Billing() {
        this.status = BillingStatus.PENDING;
        this.billingDate = LocalDate.now();
        this.subtotal = BigDecimal.ZERO;
        this.taxAmount = BigDecimal.ZERO;
        this.totalAmount = BigDecimal.ZERO;
        this.amountPaid = BigDecimal.ZERO;
        this.balanceDue = BigDecimal.ZERO;
    }

    // Getters and Setters
    
    public Integer getBillingId() {
        return billingId;
    }

    public void setBillingId(Integer billingId) {
        this.billingId = billingId;
    }

    public Integer getPatientId() {
        return patientId;
    }

    public void setPatientId(Integer patientId) {
        this.patientId = patientId;
    }

    public Integer getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(Integer appointmentId) {
        this.appointmentId = appointmentId;
    }

    public String getInvoiceNumber() {
        return invoiceNumber;
    }

    public void setInvoiceNumber(String invoiceNumber) {
        this.invoiceNumber = invoiceNumber;
    }

    public LocalDate getBillingDate() {
        return billingDate;
    }

    public void setBillingDate(LocalDate billingDate) {
        this.billingDate = billingDate;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
        calculateTotal();
    }

    public BigDecimal getTaxAmount() {
        return taxAmount;
    }

    public void setTaxAmount(BigDecimal taxAmount) {
        this.taxAmount = taxAmount;
        calculateTotal();
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public BigDecimal getAmountPaid() {
        return amountPaid;
    }

    public void setAmountPaid(BigDecimal amountPaid) {
        this.amountPaid = amountPaid;
        calculateBalanceDue();
        updateStatus();
    }

    public BigDecimal getBalanceDue() {
        return balanceDue;
    }

    public void setBalanceDue(BigDecimal balanceDue) {
        this.balanceDue = balanceDue;
    }

    public BillingStatus getStatus() {
        return status;
    }

    public void setStatus(BillingStatus status) {
        this.status = status;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getItemsJson() {
        return itemsJson;
    }

    public void setItemsJson(String itemsJson) {
        this.itemsJson = itemsJson;
    }

    public Integer getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(Integer createdBy) {
        this.createdBy = createdBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    // Business logic methods
    
    private void calculateTotal() {
        this.totalAmount = this.subtotal.add(this.taxAmount);
        calculateBalanceDue();
    }

    private void calculateBalanceDue() {
        if (this.totalAmount != null && this.amountPaid != null) {
            this.balanceDue = this.totalAmount.subtract(this.amountPaid);
        }
    }

    private void updateStatus() {
        if (this.amountPaid.compareTo(BigDecimal.ZERO) == 0) {
            this.status = BillingStatus.PENDING;
        } else if (this.amountPaid.compareTo(this.totalAmount) >= 0) {
            this.status = BillingStatus.PAID;
        } else {
            this.status = BillingStatus.PARTIALLY_PAID;
        }
    }

    /**
     * Calculate tax (18% GST by default)
     */
    public void calculateTax(double taxRate) {
        this.taxAmount = this.subtotal.multiply(BigDecimal.valueOf(taxRate / 100));
        calculateTotal();
    }

    @Override
    public String toString() {
        return "Billing{" +
                "billingId=" + billingId +
                ", invoiceNumber='" + invoiceNumber + '\'' +
                ", patientName='" + patientName + '\'' +
                ", totalAmount=" + totalAmount +
                ", status=" + status +
                '}';
    }
}
