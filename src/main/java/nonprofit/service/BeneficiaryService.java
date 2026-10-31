package nonprofit.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import nonprofit.core.DomainException;
import nonprofit.model.Beneficiary;
import nonprofit.model.Distribution;
import nonprofit.model.LookupItem;
import nonprofit.repository.DataStore;

/** Records aid distributions and builds the impact report. */
public class BeneficiaryService {

    private DataStore store;

    public BeneficiaryService(DataStore store) {
        this.store = store;
    }

    public Distribution distribute(long beneficiaryId, String item, int quantity, BigDecimal unitValue) {
        store.beneficiaries.get(beneficiaryId);
        if (item == null || item.trim().length() == 0) {
            throw new DomainException("Item is required");
        }
        if (quantity < 1) {
            throw new DomainException("Quantity must be at least 1");
        }
        if (unitValue.signum() < 0) {
            throw new DomainException("Value cannot be negative");
        }
        Distribution d = new Distribution();
        d.beneficiaryId = beneficiaryId;
        d.item = item.trim();
        d.quantity = quantity;
        d.unitValue = unitValue;
        return store.distributions.add(d);
    }

    public List<Distribution> forBeneficiary(long id) {
        List<Distribution> result = new ArrayList<Distribution>();
        for (Distribution d : store.distributions.all()) {
            if (d.beneficiaryId == id) {
                result.add(d);
            }
        }
        return result;
    }

    public List<ImpactRow> impact() {
        List<ImpactRow> rows = new ArrayList<ImpactRow>();
        for (LookupItem need : store.lookups.all()) {
            if (need.table.equals("need_categories")) {
                rows.add(rowFor(need));
            }
        }
        return rows;
    }

    private ImpactRow rowFor(LookupItem need) {
        ImpactRow row = new ImpactRow();
        row.need = need.name;
        for (Beneficiary b : store.beneficiaries.all()) {
            if (b.needCategory.equals(need.code)) {
                row.households++;
                row.people += b.householdSize;
                addDistributions(row, b.id);
            }
        }
        return row;
    }

    private void addDistributions(ImpactRow row, long beneficiaryId) {
        for (Distribution d : forBeneficiary(beneficiaryId)) {
            row.distributions++;
            row.value = row.value.add(d.unitValue.multiply(new BigDecimal(d.quantity)));
        }
    }
}
