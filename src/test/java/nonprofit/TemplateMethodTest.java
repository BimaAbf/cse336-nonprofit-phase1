package nonprofit;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.List;

import nonprofit.core.DomainException;
import nonprofit.model.Donation;
import nonprofit.model.Volunteer;
import nonprofit.model.VolunteerAssignment;
import nonprofit.patterns.template.classes.PrintedDocument;
import nonprofit.patterns.template.interfaces.DocumentTemplate;

/**
 * Template Method: DocumentTemplate.generate() fixes the steps; four subclasses fill them.
 * Sample data: event 5 is Completed and volunteers 1-5 logged hours on it.
 */
public class TemplateMethodTest extends WebTestCase {

    private static final long COMPLETED_EVENT = 5;

    private long receivedDonation() {
        return app.store.donations().where(Donation::isReceived).get(0).getId();
    }

    private long volunteerWithoutHours() {
        return app.store.volunteers().where(v -> app.volunteers.assignmentsForVolunteer(v.getId()).isEmpty())
                .get(0).getId();
    }

    private List<PrintedDocument> allFourKinds() {
        long donor = app.store.donations().get(receivedDonation()).getDonorId();
        return List.of(app.documents.receipt(receivedDonation()),
                app.documents.taxStatement(donor, app.store.donations().get(receivedDonation()).getDonationDate().getYear()),
                app.documents.volunteerCertificate(1), app.documents.attendanceReport(COMPLETED_EVENT));
    }

    public void testTheTemplateMethodIsFinalAndThePrimitiveStepsAreAbstract() throws Exception {
        Method generate = DocumentTemplate.class.getMethod("generate");
        assertTrue("subclasses must not change the order of the steps", Modifier.isFinal(generate.getModifiers()));
        for (String step : List.of("kind", "documentNumber", "title", "addRecipient", "addBody", "addTotals")) {
            boolean found = false;
            for (Method m : DocumentTemplate.class.getDeclaredMethods()) {
                if (m.getName().equals(step)) {
                    assertTrue(step + " is a primitive operation", Modifier.isAbstract(m.getModifiers()));
                    found = true;
                }
            }
            assertTrue(step, found);
        }
    }

    public void testEveryKindOfDocumentGetsTheSameFixedSteps() {
        for (PrintedDocument d : allFourKinds()) {
            assertEquals(d.kind(), "Nour Community Foundation", d.letterhead().get(0));
            assertFalse(d.kind(), d.number().isBlank());
            assertFalse(d.kind(), d.recipient().isEmpty());
            assertFalse(d.kind(), d.totals().isEmpty());
            assertTrue(d.kind(), d.footer().startsWith("Issued by Nour Community Foundation"));
        }
    }

    public void testEachSubclassFillsTheStepsThatVary() {
        List<PrintedDocument> docs = allFourKinds();
        PrintedDocument receipt = docs.get(0);
        assertTrue(receipt.facts().stream().anyMatch(f -> f.label().equals("Amount")));
        assertEquals("Tax-deductible amount", receipt.totals().get(0).label());

        PrintedDocument statement = docs.get(1);
        assertEquals(4, statement.columns().size());
        assertFalse(statement.rows().isEmpty());

        PrintedDocument certificate = docs.get(2);
        assertTrue(certificate.paragraphs().get(0).startsWith("This certifies that"));
        assertEquals("Total hours", certificate.totals().get(0).label());

        PrintedDocument report = docs.get(3);
        assertEquals("Registered", report.totals().get(0).label());
    }

    public void testHooksKeepTheirDefaultUnlessASubclassOverridesThem() {
        List<PrintedDocument> docs = allFourKinds();
        assertTrue("receipt: default signature", docs.get(0).isSigned());
        assertFalse("attendance report overrides needsSignature()", docs.get(3).isSigned());
        assertFalse("receipt overrides closingMessage()", docs.get(0).closing().isBlank());
        assertTrue("statement keeps the empty default closing", docs.get(1).closing().isBlank());
    }

    public void testTheCertificateHookRefusesAVolunteerWithoutHours() {
        try {
            app.documents.volunteerCertificate(volunteerWithoutHours());
            fail("checkIssuable() must refuse");
        } catch (DomainException expected) {
            assertTrue(expected.getMessage().contains("no hours on completed events"));
        }
    }

    public void testTheCertificateCountsOnlyCompletedEvents() {
        Volunteer volunteer = app.store.volunteers().get(1);
        String before = app.documents.volunteerCertificate(volunteer.getId()).totals().get(0).value();
        VolunteerAssignment open = app.volunteers.assign(1, volunteer.getId(), "balanced");   // event 1 is Open
        app.volunteers.logHours(open.getId(), "6");
        assertEquals(before, app.documents.volunteerCertificate(volunteer.getId()).totals().get(0).value());
    }

    /** A new kind of document is one new subclass; generate() is reused unchanged. */
    public void testANewDocumentIsJustOneMoreSubclass() {
        PrintedDocument memo = new DocumentTemplate() {
            protected String kind() { return "Memo"; }
            protected String documentNumber() { return "M-1"; }
            protected String title() { return "Board memo"; }
            protected void addRecipient(PrintedDocument d) { d.addressedTo("To", List.of("Board")); }
            protected void addBody(PrintedDocument d) { d.paragraph("Quarterly figures attached."); }
            protected void addTotals(PrintedDocument d) { d.total("Pages", "1"); }
        }.generate();
        assertEquals("Nour Community Foundation", memo.letterhead().get(0));
        assertTrue(memo.isSigned());
        assertTrue(memo.footer().startsWith("Issued by"));
    }

    public void testThePrintedPages() throws Exception {
        assertTrue(get("/volunteers/1/certificate").body().contains("Certificate of volunteer service"));
        assertTrue(get("/volunteers/1").body().contains("/volunteers/1/certificate"));
        assertEquals(400, get("/volunteers/" + volunteerWithoutHours() + "/certificate").statusCode());
        String report = get("/events/" + COMPLETED_EVENT + "/attendance-report").body();
        assertTrue(report.contains("AR-000005"));
        assertTrue(get("/donations/" + receivedDonation() + "/receipt").body().contains("Tax-deductible amount"));
    }
}
