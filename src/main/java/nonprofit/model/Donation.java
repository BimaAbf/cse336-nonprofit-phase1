package nonprofit.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import nonprofit.core.Money;

/** One gift. Status is "Pledged" (promised, cheque not cleared) or "Received". */
public class Donation extends Entity {

    private static final long serialVersionUID = 1L;

    private long donorId;
    private BigDecimal amount = Money.ZERO;
    private String currency = "EGP";
    private long donationTypeId;
    private long paymentMethodId;
    private String status = "Pledged";
    private LocalDate donationDate = LocalDate.now();
    private String reference = "";          // gateway transaction id, cheque or appraisal number
    private String inKindDescription = "";
    private BigDecimal benefitValue = Money.ZERO;  // value the donor received back (gala dinner)
    private String receiptNo = "";
    private String notes = "";

    public long getDonorId() { return donorId; }
    public void setDonorId(long donorId) { this.donorId = donorId; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = Money.of(amount); }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public long getDonationTypeId() { return donationTypeId; }
    public void setDonationTypeId(long donationTypeId) { this.donationTypeId = donationTypeId; }
    public long getPaymentMethodId() { return paymentMethodId; }
    public void setPaymentMethodId(long paymentMethodId) { this.paymentMethodId = paymentMethodId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public boolean isReceived() { return "Received".equals(status); }
    public LocalDate getDonationDate() { return donationDate; }
    public void setDonationDate(LocalDate donationDate) { this.donationDate = donationDate; }
    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = Fields.text(reference); }
    public String getInKindDescription() { return inKindDescription; }
    public void setInKindDescription(String text) { this.inKindDescription = Fields.text(text); }
    public BigDecimal getBenefitValue() { return benefitValue; }
    public void setBenefitValue(BigDecimal benefitValue) { this.benefitValue = Money.of(benefitValue); }
    public String getReceiptNo() { return receiptNo; }
    public void setReceiptNo(String receiptNo) { this.receiptNo = receiptNo; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = Fields.text(notes); }
}
