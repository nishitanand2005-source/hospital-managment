package com.example.hospital.service;

import com.example.hospital.dao.BillingDAO;
import com.example.hospital.dao.BillingDAOImpl;
import com.example.hospital.model.Billing;

import java.math.BigDecimal;
import java.util.List;

/**
 * Service layer for billing operations.
 * Handles business logic and validation.
 */
public class BillingService {
    private final BillingDAO billingDAO;

    public BillingService() {
        this.billingDAO = new BillingDAOImpl();
    }

    public BillingService(BillingDAO billingDAO) {
        this.billingDAO = billingDAO;
    }

    /**
     * Create a new billing with automatic invoice number generation
     */
    public Integer createBilling(Billing billing) {
        if (billing.getInvoiceNumber() == null || billing.getInvoiceNumber().isEmpty()) {
            billing.setInvoiceNumber(billingDAO.generateInvoiceNumber());
        }
        
        // Calculate tax if not set (18% GST)
        if (billing.getTaxAmount().compareTo(BigDecimal.ZERO) == 0 && 
            billing.getSubtotal().compareTo(BigDecimal.ZERO) > 0) {
            billing.calculateTax(18.0);
        }
        
        return billingDAO.createBilling(billing);
    }

    /**
     * Get billing by ID
     */
    public Billing getBillingById(Integer billingId) {
        return billingDAO.getBillingById(billingId);
    }

    /**
     * Get billing by invoice number
     */
    public Billing getBillingByInvoiceNumber(String invoiceNumber) {
        return billingDAO.getBillingByInvoiceNumber(invoiceNumber);
    }

    /**
     * Get all billings for a patient
     */
    public List<Billing> getBillingsByPatientId(Integer patientId) {
        return billingDAO.getBillingsByPatientId(patientId);
    }

    /**
     * Get all billings
     */
    public List<Billing> getAllBillings() {
        return billingDAO.getAllBillings();
    }

    /**
     * Update billing
     */
    public boolean updateBilling(Billing billing) {
        return billingDAO.updateBilling(billing);
    }

    /**
     * Delete billing
     */
    public boolean deleteBilling(Integer billingId) {
        return billingDAO.deleteBilling(billingId);
    }

    /**
     * Get pending billings
     */
    public List<Billing> getPendingBillings() {
        return billingDAO.getPendingBillings();
    }

    /**
     * Get overdue billings
     */
    public List<Billing> getOverdueBillings() {
        return billingDAO.getOverdueBillings();
    }

    /**
     * Process payment for a billing
     */
    public boolean processPayment(Integer billingId, BigDecimal amount, Billing.PaymentMethod method) {
        Billing billing = billingDAO.getBillingById(billingId);
        if (billing == null) {
            return false;
        }

        BigDecimal newAmountPaid = billing.getAmountPaid().add(amount);
        billing.setAmountPaid(newAmountPaid);
        billing.setPaymentMethod(method);

        return billingDAO.updateBilling(billing);
    }
}
