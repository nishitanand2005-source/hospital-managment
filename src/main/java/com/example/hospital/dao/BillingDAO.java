package com.example.hospital.dao;

import com.example.hospital.model.Billing;
import java.util.List;

/**
 * Data Access Object interface for Billing operations.
 */
public interface BillingDAO {
    
    /**
     * Create a new billing record
     */
    Integer createBilling(Billing billing);
    
    /**
     * Get billing by ID
     */
    Billing getBillingById(Integer billingId);
    
    /**
     * Get billing by invoice number
     */
    Billing getBillingByInvoiceNumber(String invoiceNumber);
    
    /**
     * Get all billing records for a patient
     */
    List<Billing> getBillingsByPatientId(Integer patientId);
    
    /**
     * Get all billing records
     */
    List<Billing> getAllBillings();
    
    /**
     * Update billing record
     */
    boolean updateBilling(Billing billing);
    
    /**
     * Delete billing record
     */
    boolean deleteBilling(Integer billingId);
    
    /**
     * Get pending billings
     */
    List<Billing> getPendingBillings();
    
    /**
     * Get overdue billings
     */
    List<Billing> getOverdueBillings();
    
    /**
     * Generate unique invoice number
     */
    String generateInvoiceNumber();
}
