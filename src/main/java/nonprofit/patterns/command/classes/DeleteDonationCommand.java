package nonprofit.patterns.command.classes;

import nonprofit.model.Donation;
import nonprofit.model.service.DonationService;
import nonprofit.patterns.command.interfaces.Command;

/**
 * PATTERN: Command | ROLE: ConcreteCommand - delete a donation. Receiver: DonationService.
 * The command keeps a copy of the deleted record so undo can put it back with the same id.
 */
public class DeleteDonationCommand implements Command {

    private final DonationService donations;
    private final long donationId;
    private Donation deleted;

    public DeleteDonationCommand(DonationService donations, long donationId) {
        this.donations = donations;
        this.donationId = donationId;
    }

    @Override
    public void execute() {
        deleted = donations.get(donationId);
        donations.delete(donationId);
    }

    @Override
    public void undo() {
        donations.restore(deleted);
    }

    @Override
    public String description() {
        return "Deleted donation #" + donationId + " (" + deleted.getAmount().toPlainString() + ", "
                + deleted.getStatus() + ")";
    }

    public long donorId() {
        return deleted.getDonorId();
    }
}
