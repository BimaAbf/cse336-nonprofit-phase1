package nonprofit.service;

import java.math.BigDecimal;

import nonprofit.core.Money;

/** One line of the impact report (per need category). */
public class ImpactRow {
    public String need = "";
    public int households;
    public int people;
    public int distributions;
    public BigDecimal value = Money.ZERO;
}
