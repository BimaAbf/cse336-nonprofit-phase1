package nonprofit.patterns.strategy.communication;

/** Picks the communication strategy for a kind of recipient. */
public class CommunicationStrategies {
    public static CommunicationStrategy forKind(String kind) {
        if ("volunteer".equals(kind)) {
            return new VolunteerCommunicationStrategy();
        }
        if ("beneficiary".equals(kind)) {
            return new BeneficiaryCommunicationStrategy();
        }
        return new DonorCommunicationStrategy();
    }
}
