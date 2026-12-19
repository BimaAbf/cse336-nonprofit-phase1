package nonprofit.patterns.command;

import nonprofit.model.Distribution;
import nonprofit.model.service.BeneficiaryService;

/** PATTERN: Command | ROLE: ConcreteCommand - record aid given to a beneficiary. Receiver: BeneficiaryService. */
public class RecordDistributionCommand implements Command {

    private final BeneficiaryService beneficiaries;
    private final long beneficiaryId;
    private final String item;
    private final String quantity;
    private final String unitValue;
    private Distribution distribution;

    public RecordDistributionCommand(BeneficiaryService beneficiaries, long beneficiaryId, String item,
                                     String quantity, String unitValue) {
        this.beneficiaries = beneficiaries;
        this.beneficiaryId = beneficiaryId;
        this.item = item;
        this.quantity = quantity;
        this.unitValue = unitValue;
    }

    @Override
    public void execute() {
        distribution = beneficiaries.recordDistribution(beneficiaryId, item, quantity, unitValue);
    }

    @Override
    public void undo() {
        beneficiaries.deleteDistribution(distribution.getId());
    }

    @Override
    public String description() {
        return "Gave " + distribution.getQuantity() + " x " + distribution.getItem() + " to beneficiary #" + beneficiaryId;
    }
}
