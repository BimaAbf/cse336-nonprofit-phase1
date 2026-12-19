package nonprofit.model.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import nonprofit.core.Money;
import nonprofit.core.ValidationException;
import nonprofit.model.Beneficiary;
import nonprofit.model.Distribution;
import nonprofit.model.Fields;
import nonprofit.model.repository.DataStore;
import nonprofit.model.repository.LookupTable;
import nonprofit.patterns.observer.EventBus;
import nonprofit.patterns.observer.Events;

/** Beneficiary Management: distribution of resources and a simple impact summary. */
public class BeneficiaryService {

    /** Programme monitoring figures for one need category. */
    public record ImpactSummary(String needCategory, int households, int people, int distributions,
                                BigDecimal value) {
    }

    private final DataStore store;
    private final EventBus bus;

    public BeneficiaryService(DataStore store, EventBus bus) {
        this.store = store;
        this.bus = bus;
    }

    public List<Distribution> distributionsFor(long beneficiaryId) {
        return store.distributions().where(d -> d.getBeneficiaryId() == beneficiaryId).stream()
                .sorted(Comparator.comparing(Distribution::getDistributedOn).reversed()).toList();
    }

    public Distribution recordDistribution(long beneficiaryId, String item, String quantityText,
                                           String unitValueText) {
        int quantity = quantityText == null || quantityText.isBlank() ? 0 : Fields.number(quantityText);
        if (item == null || item.isBlank() || quantity < 1) {
            throw new ValidationException(List.of("Item and a quantity of at least 1 are required."));
        }
        store.beneficiaries().get(beneficiaryId);
        Distribution distribution = store.distributions().add(new Distribution(beneficiaryId, item,
                quantity, Money.of(unitValueText), LocalDate.now()));
        bus.publish(new Events.DistributionRecorded(distribution.getId(), beneficiaryId,
                distribution.totalValue()));
        return distribution;
    }

    /** Remove a distribution (used to undo "record distribution"). */
    public void deleteDistribution(long distributionId) {
        Distribution distribution = store.distributions().get(distributionId);
        store.distributions().delete(distributionId);
        bus.publish(new Events.RecordChanged("Distribution", distributionId, "deleted", distribution.getItem()));
    }

    public List<ImpactSummary> impactByNeed() {
        List<ImpactSummary> summaries = new ArrayList<>();
        List<Beneficiary> beneficiaries = store.beneficiaries().all();
        List<Distribution> distributions = store.distributions().all();
        for (Map.Entry<Long, String> category : store.lookupNames(LookupTable.NEED_CATEGORIES).entrySet()) {
            List<Beneficiary> households = beneficiaries.stream()
                    .filter(b -> b.getNeedCategoryId() == category.getKey()).toList();
            Set<Long> ids = households.stream().map(Beneficiary::getId).collect(Collectors.toSet());
            List<Distribution> given = distributions.stream()
                    .filter(d -> ids.contains(d.getBeneficiaryId())).toList();
            summaries.add(new ImpactSummary(category.getValue(), households.size(),
                    households.stream().mapToInt(Beneficiary::getHouseholdSize).sum(), given.size(),
                    given.stream().map(Distribution::totalValue).reduce(Money.ZERO, BigDecimal::add)));
        }
        return summaries;
    }
}
