package nonprofit.patterns.command;

import nonprofit.model.Donation;
import nonprofit.model.service.DonationService;

/** PATTERN: Command | ROLE: ConcreteCommand - a pledge has been paid. Receiver: DonationService. */
public class MarkDonationReceivedCommand implements Command {

    private final DonationService donations;
    private final long donationId;
    private Donation donation;

    public MarkDonationReceivedCommand(DonationService donations, long donationId) {
        this.donations = donations;
        this.donationId = donationId;
    }

    @Override
    public void execute() {
        donation = donations.markReceived(donationId);
    }

    @Override
    public void undo() {
        donation = donations.markPledged(donationId);
    }

    @Override
    public String description() {
        return "Marked donation #" + donationId + " (" + donation.getAmount().toPlainString() + ") as received";
    }

    public long donorId() {
        return donation.getDonorId();
    }
}
