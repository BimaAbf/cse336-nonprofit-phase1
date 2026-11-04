package nonprofit;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import nonprofit.model.Donation;
import nonprofit.model.Event;
import nonprofit.model.Message;
import nonprofit.model.Recipient;
import nonprofit.model.Volunteer;
import nonprofit.model.repository.LookupTable;
import nonprofit.patterns.strategy.communication.BeneficiaryCommunicationStrategy;
import nonprofit.patterns.strategy.communication.DonorCommunicationStrategy;
import nonprofit.patterns.strategy.communication.VolunteerCommunicationStrategy;
import nonprofit.patterns.strategy.matching.AvailabilityMatchStrategy;
import nonprofit.patterns.strategy.matching.BalancedMatchStrategy;
import nonprofit.patterns.strategy.matching.SkillMatchStrategy;
import nonprofit.patterns.strategy.matching.VolunteerMatcher;
import nonprofit.patterns.strategy.tax.BenefitAdjustedStrategy;
import nonprofit.patterns.strategy.tax.FullDeductionStrategy;
import nonprofit.patterns.strategy.tax.InKindAppraisalStrategy;
import nonprofit.patterns.strategy.tax.TaxDeductionStrategy;

/** Strategy: interchangeable algorithms for tax deduction, volunteer matching and communication. */
public class StrategyTest extends AppTestCase {

    private static Donation donation(String amount, String reference, String benefit) {
        Donation d = new Donation();
        d.setAmount(new BigDecimal(amount));
        d.setReference(reference);
        d.setBenefitValue(new BigDecimal(benefit));
        return d;
    }

    // ---------------------------------------------------------------- tax deduction
    public void testEachTaxStrategyComputesItsOwnDeductibleAmount() {
        assertEquals(new BigDecimal("1000.00"), new FullDeductionStrategy().calculate(donation("1000", "", "0")).deductible());
        assertEquals(new BigDecimal("0.00"), new InKindAppraisalStrategy().calculate(donation("800", "", "0")).deductible());
        assertEquals(new BigDecimal("800.00"), new InKindAppraisalStrategy().calculate(donation("800", "APR-7", "0")).deductible());
        assertEquals(new BigDecimal("300.00"), new BenefitAdjustedStrategy().calculate(donation("1500", "", "1200")).deductible());
        assertEquals(new BigDecimal("0.00"), new BenefitAdjustedStrategy().calculate(donation("500", "", "1200")).deductible());
    }

    public void testTaxStrategyIsChosenFromTheLookupTableRule() {
        assertTrue(TaxDeductionStrategy.forRule("benefit") instanceof BenefitAdjustedStrategy);
        assertTrue(TaxDeductionStrategy.forRule("unknown") instanceof FullDeductionStrategy);
        Donation gala = donation("1500", "", "1200");
        gala.setDonationTypeId(lookupId(LookupTable.DONATION_TYPES, "gala_ticket"));
        assertEquals(new BigDecimal("300.00"), app.donations.deductionFor(gala).deductible());
    }

    // ---------------------------------------------------------------- volunteer matching
    private static Event friday() {
        Event event = new Event();
        event.set("start_at", "2026-11-13T10:00");       // a Friday
        event.set("required_skill_ids", "1,2");
        return event;
    }

    private static Volunteer volunteer(long id, String name, String status, String skills, String days) {
        Volunteer v = new Volunteer();
        v.setId(id);
        v.set("full_name", name);
        v.set("status", status);
        v.set("skill_ids", skills);
        v.set("availability", days);
        return v;
    }

    private static List<Volunteer> people() {
        return List.of(volunteer(1, "Skilled but busy", "Active", "1,2", "Mon"),
                volunteer(2, "Free on Friday", "Active", "", "Fri"),
                volunteer(3, "On leave", "On leave", "1,2", "Fri"));
    }

    private static List<Long> ids(List<VolunteerMatcher.Match> matches) {
        return matches.stream().map(m -> m.volunteer().getId()).toList();
    }

    public void testSwappingTheMatchingStrategyChangesTheRanking() {
        VolunteerMatcher matcher = new VolunteerMatcher(new SkillMatchStrategy());
        assertEquals(List.of(1L), ids(matcher.rank(people(), friday(), 10)));

        matcher.setStrategy(new AvailabilityMatchStrategy());
        assertEquals(List.of(2L), ids(matcher.rank(people(), friday(), 10)));

        matcher.setStrategy(new BalancedMatchStrategy());
        List<VolunteerMatcher.Match> ranked = matcher.rank(people(), friday(), 10);
        assertEquals("60 points beat 40 points", List.of(1L, 2L), ids(ranked));
        assertEquals(new BigDecimal("60.00"), ranked.get(0).score());
    }

    public void testInactiveVolunteersAreNeverSuggested() {
        List<VolunteerMatcher.Match> ranked = new VolunteerMatcher(new AvailabilityMatchStrategy()).rank(people(), friday(), 10);
        assertFalse(ids(ranked).contains(3L));
    }

    public void testTheAssignmentRemembersWhichStrategyChoseTheVolunteer() {
        long volunteerId = app.volunteers.suggest(1, "skills").get(0).volunteer().getId();
        assertEquals("skills", app.volunteers.assign(1, volunteerId, "skills").getMatchStrategy());
    }

    // ---------------------------------------------------------------- communication
    public void testDonorStrategyUsesThePreferredChannelOnlyWithConsent() {
        DonorCommunicationStrategy strategy = new DonorCommunicationStrategy();
        Recipient keen = new Recipient("donor", 1, "A", "a@example.com", "+20100", "en", Set.of("email", "whatsapp"), "whatsapp");
        Recipient noWhatsapp = new Recipient("donor", 2, "B", "b@example.com", "+20100", "en", Set.of("email"), "whatsapp");
        assertEquals(List.of("whatsapp"), strategy.selectChannels(keen, false));
        assertEquals(List.of("email"), strategy.selectChannels(noWhatsapp, false));
    }

    public void testVolunteerStrategySwitchesToAFastChannelWhenUrgent() {
        Recipient volunteer = new Recipient("volunteer", 1, "V", "v@example.com", "+20100", "en", Set.of("email", "sms"), "email");
        VolunteerCommunicationStrategy strategy = new VolunteerCommunicationStrategy();
        assertEquals(List.of("email"), strategy.selectChannels(volunteer, false));
        assertEquals(List.of("sms"), strategy.selectChannels(volunteer, true));
    }

    public void testBeneficiaryWithoutConsentIsNotContacted() {
        Recipient silent = new Recipient("beneficiary", 1, "B", "", "+20100", "ar", Set.of(), "sms");
        assertTrue(new BeneficiaryCommunicationStrategy().selectChannels(silent, false).isEmpty());
        List<Message> log = app.communication.send(silent, "announcement", "Hi", "Text", false, java.util.Map.of());
        assertEquals(1, log.size());
        assertEquals("no_consent", log.get(0).getStatus());
    }
}
