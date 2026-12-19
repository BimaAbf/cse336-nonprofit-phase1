package nonprofit.patterns.strategy.classes;

import java.util.Map;

import nonprofit.patterns.strategy.interfaces.CommunicationStrategy;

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
