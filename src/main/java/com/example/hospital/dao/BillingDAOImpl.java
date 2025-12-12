package com.example.hospital.dao;

import com.example.hospital.model.Billing;
import com.example.hospital.util.DatabaseUtil;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementation of BillingDAO using JDBC.
 */
public class BillingDAOImpl implements BillingDAO {

    @Override
    public Integer createBilling(Billing billing) {
        String sql = "INSERT INTO billings (patient_id, appointment_id, invoice_number, billing_date, " +
                    "subtotal, tax_amount, total_amount, amount_paid, balance_due, status, " +
                    "payment_method, description, items_json, created_by, created_at) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, billing.getPatientId());
            stmt.setObject(2, billing.getAppointmentId());
            stmt.setString(3, billing.getInvoiceNumber());
            stmt.setString(4, billing.getBillingDate().toString());
            stmt.setBigDecimal(5, billing.getSubtotal());
            stmt.setBigDecimal(6, billing.getTaxAmount());
            stmt.setBigDecimal(7, billing.getTotalAmount());
            stmt.setBigDecimal(8, billing.getAmountPaid());
            stmt.setBigDecimal(9, billing.getBalanceDue());
            stmt.setString(10, billing.getStatus().name());
            stmt.setString(11, billing.getPaymentMethod() != null ? billing.getPaymentMethod().name() : null);
            stmt.setString(12, billing.getDescription());
            stmt.setString(13, billing.getItemsJson());
            stmt.setObject(14, billing.getCreatedBy());
            stmt.setString(15, LocalDateTime.now().toString());
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        return generatedKeys.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public Billing getBillingById(Integer billingId) {
        String sql = "SELECT b.*, p.name as patient_name FROM billings b " +
                    "LEFT JOIN patients p ON b.patient_id = p.id WHERE b.id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, billingId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return extractBillingFromResultSet(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public Billing getBillingByInvoiceNumber(String invoiceNumber) {
        String sql = "SELECT b.*, p.name as patient_name FROM billings b " +
                    "LEFT JOIN patients p ON b.patient_id = p.id WHERE b.invoice_number = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, invoiceNumber);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return extractBillingFromResultSet(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<Billing> getBillingsByPatientId(Integer patientId) {
        String sql = "SELECT b.*, p.name as patient_name FROM billings b " +
                    "LEFT JOIN patients p ON b.patient_id = p.id WHERE b.patient_id = ? " +
                    "ORDER BY b.billing_date DESC";
        
        List<Billing> billings = new ArrayList<>();
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, patientId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                billings.add(extractBillingFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return billings;
    }

    @Override
    public List<Billing> getAllBillings() {
        String sql = "SELECT b.*, p.name as patient_name FROM billings b " +
                    "LEFT JOIN patients p ON b.patient_id = p.id ORDER BY b.billing_date DESC";
        
        List<Billing> billings = new ArrayList<>();
        
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                billings.add(extractBillingFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return billings;
    }

    @Override
    public boolean updateBilling(Billing billing) {
        String sql = "UPDATE billings SET patient_id = ?, appointment_id = ?, billing_date = ?, " +
                    "subtotal = ?, tax_amount = ?, total_amount = ?, amount_paid = ?, balance_due = ?, " +
                    "status = ?, payment_method = ?, description = ?, items_json = ?, updated_at = ? " +
                    "WHERE id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, billing.getPatientId());
            stmt.setObject(2, billing.getAppointmentId());
            stmt.setString(3, billing.getBillingDate().toString());
            stmt.setBigDecimal(4, billing.getSubtotal());
            stmt.setBigDecimal(5, billing.getTaxAmount());
            stmt.setBigDecimal(6, billing.getTotalAmount());
            stmt.setBigDecimal(7, billing.getAmountPaid());
            stmt.setBigDecimal(8, billing.getBalanceDue());
            stmt.setString(9, billing.getStatus().name());
            stmt.setString(10, billing.getPaymentMethod() != null ? billing.getPaymentMethod().name() : null);
            stmt.setString(11, billing.getDescription());
            stmt.setString(12, billing.getItemsJson());
            stmt.setString(13, LocalDateTime.now().toString());
            stmt.setInt(14, billing.getBillingId());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean deleteBilling(Integer billingId) {
        String sql = "DELETE FROM billings WHERE id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, billingId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public List<Billing> getPendingBillings() {
        String sql = "SELECT b.*, p.name as patient_name FROM billings b " +
                    "LEFT JOIN patients p ON b.patient_id = p.id " +
                    "WHERE b.status IN ('PENDING', 'PARTIALLY_PAID') " +
                    "ORDER BY b.billing_date DESC";
        
        List<Billing> billings = new ArrayList<>();
        
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                billings.add(extractBillingFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return billings;
    }

    @Override
    public List<Billing> getOverdueBillings() {
        String sql = "SELECT b.*, p.name as patient_name FROM billings b " +
                    "LEFT JOIN patients p ON b.patient_id = p.id " +
                    "WHERE b.status = 'OVERDUE' ORDER BY b.billing_date ASC";
        
        List<Billing> billings = new ArrayList<>();
        
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                billings.add(extractBillingFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return billings;
    }

    @Override
    public String generateInvoiceNumber() {
        String prefix = "INV";
        String datePart = LocalDate.now().toString().replace("-", "");
        
        String sql = "SELECT COUNT(*) as count FROM billings WHERE invoice_number LIKE ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, prefix + datePart + "%");
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                int count = rs.getInt("count") + 1;
                return String.format("%s%s%04d", prefix, datePart, count);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return prefix + datePart + "0001";
    }

    private Billing extractBillingFromResultSet(ResultSet rs) throws SQLException {
        Billing billing = new Billing();
        billing.setBillingId(rs.getInt("id"));
        billing.setPatientId(rs.getInt("patient_id"));
        
        Integer appointmentId = rs.getObject("appointment_id", Integer.class);
        billing.setAppointmentId(appointmentId);
        
        billing.setInvoiceNumber(rs.getString("invoice_number"));
        billing.setBillingDate(LocalDate.parse(rs.getString("billing_date")));
        billing.setSubtotal(rs.getBigDecimal("subtotal"));
        billing.setTaxAmount(rs.getBigDecimal("tax_amount"));
        billing.setTotalAmount(rs.getBigDecimal("total_amount"));
        billing.setAmountPaid(rs.getBigDecimal("amount_paid"));
        billing.setBalanceDue(rs.getBigDecimal("balance_due"));
        
        String status = rs.getString("status");
        if (status != null) {
            billing.setStatus(Billing.BillingStatus.valueOf(status));
        }
        
        String paymentMethod = rs.getString("payment_method");
        if (paymentMethod != null) {
            billing.setPaymentMethod(Billing.PaymentMethod.valueOf(paymentMethod));
        }
        
        billing.setDescription(rs.getString("description"));
        billing.setItemsJson(rs.getString("items_json"));
        
        Integer createdBy = rs.getObject("created_by", Integer.class);
        billing.setCreatedBy(createdBy);
        
        String createdAt = rs.getString("created_at");
        if (createdAt != null) {
            billing.setCreatedAt(LocalDateTime.parse(createdAt));
        }
        
        String updatedAt = rs.getString("updated_at");
        if (updatedAt != null) {
            billing.setUpdatedAt(LocalDateTime.parse(updatedAt));
        }
        
        billing.setPatientName(rs.getString("patient_name"));
        
        return billing;
    }
}
