package app.g_agent.payment_service.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public class PaymentDto {
    private Long id;

    @JsonProperty("company_id")
    private Long companyId;

    @JsonProperty("contact_id")
    private Long contactId;

    @NotEmpty(message = "Reference number is mandatory")
    @NotNull(message = "Reference number is mandatory")
    @JsonProperty("reference_number")
    private String referenceNumber;

    @NotEmpty(message = "Payment mode is mandatory")
    @NotNull(message = "Payment mode is mandatory")
    @JsonProperty("payment_mode")
    private String paymentMode;

    @NotEmpty(message = "Amount is mandatory")
    @NotNull(message = "Amount is mandatory")
    @JsonProperty("amount")
    private BigDecimal amount;

    @NotEmpty(message = "Payment date is mandatory")
    @NotNull(message = "Payment date is mandatory")
    @JsonProperty("payment_date")
    private LocalDateTime paymentDate;

    @NotEmpty(message = "SMS sent status is mandatory")
    @NotNull(message = "SMS sent status is mandatory")
    @JsonProperty("sms_sent")
    private String smsSent;

    @JsonProperty("created_at")
    private LocalDateTime createdAt;

    @JsonProperty("updated_at")
    private LocalDateTime updatedAt;

    @JsonProperty("updated_by")
    private Long updatedBy;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCompanyId() {
        return companyId;
    }

    public void setCompanyId(Long companyId) {
        this.companyId = companyId;
    }

    public Long getContactId() {
        return contactId;
    }

    public void setContactId(Long contactId) {
        this.contactId = contactId;
    }

    public String getReferenceNumber() {
        return referenceNumber;
    }

    public void setReferenceNumber(String referenceNumber) {
        this.referenceNumber = referenceNumber;
    }

    public String getPaymentMode() {
        return paymentMode;
    }

    public void setPaymentMode(String paymentMode) {
        this.paymentMode = paymentMode;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(LocalDateTime paymentDate) {
        this.paymentDate = paymentDate;
    }

    public String getSmsSent() {
        return smsSent;
    }

    public void setSmsSent(String smsSent) {
        this.smsSent = smsSent;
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

    public Long getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(Long updatedBy) {
        this.updatedBy = updatedBy;
    }
}
