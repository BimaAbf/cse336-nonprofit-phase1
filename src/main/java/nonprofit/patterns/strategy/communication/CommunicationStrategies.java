package nonprofit.patterns.strategy.communication;

import java.util.Map;

/** The strategy used for each kind of recipient. */
public final class CommunicationStrategies {

    private CommunicationStrategies() {
    }

    public static Map<String, CommunicationStrategy> byRecipientKind() {
        return Map.of(
                "donor", new DonorCommunicationStrategy(),
                "volunteer", new VolunteerCommunicationStrategy(),
                "beneficiary", new BeneficiaryCommunicationStrategy(),
                "attendee", new AttendeeCommunicationStrategy());
    }
}
