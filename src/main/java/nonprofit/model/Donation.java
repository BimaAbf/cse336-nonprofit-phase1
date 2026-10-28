package nonprofit.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import nonprofit.core.Money;

/** A gift or pledge; type and method hold lookup codes. */
public class Donation extends Entity {
    public long donorId;
    public BigDecimal amount = Money.ZERO;
    public String donationType = "";
    public String paymentMethod = "";
    public String status = "Pledged";
    public String reference = "";
    public BigDecimal benefitValue = Money.ZERO;
    public String receiptNo = "";
    public LocalDate date = LocalDate.now();
}
