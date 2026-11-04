package nonprofit.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import nonprofit.core.Money;

/** Goods or a service given to a beneficiary (food box, school kit, rent support...). */
public class Distribution extends Entity {

    private static final long serialVersionUID = 1L;

    private final long beneficiaryId;
    private final String item;
    private final int quantity;
    private final BigDecimal unitValue;
    private final LocalDate distributedOn;

    public Distribution(long beneficiaryId, String item, int quantity, BigDecimal unitValue,
                        LocalDate distributedOn) {
        this.beneficiaryId = beneficiaryId;
        this.item = Fields.text(item);
        this.quantity = quantity;
        this.unitValue = Money.of(unitValue);
        this.distributedOn = distributedOn;
    }

    public long getBeneficiaryId() { return beneficiaryId; }
    public String getItem() { return item; }
    public int getQuantity() { return quantity; }
    public BigDecimal getUnitValue() { return unitValue; }
    public LocalDate getDistributedOn() { return distributedOn; }

    public BigDecimal totalValue() {
        return unitValue.multiply(BigDecimal.valueOf(quantity));
    }
}
