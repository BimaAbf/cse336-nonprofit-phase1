package nonprofit.model;

import java.math.BigDecimal;
import nonprofit.core.Money;

/** Goods handed to a beneficiary. */
public class Distribution extends Entity {
    public long beneficiaryId;
    public String item = "";
    public int quantity = 1;
    public BigDecimal unitValue = Money.ZERO;
}
