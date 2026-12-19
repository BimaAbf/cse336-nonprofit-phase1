package nonprofit.view;

import static nonprofit.view.Html.esc;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import nonprofit.controller.Request;
import nonprofit.model.Event;
import nonprofit.model.EventRegistration;
import nonprofit.model.VolunteerAssignment;
import nonprofit.patterns.state.EventState;
import nonprofit.patterns.strategy.matching.MatchingStrategy;
import nonprofit.patterns.strategy.matching.VolunteerMatcher;

/** One event: details, registration and attendance, assigned volunteers and matching suggestions. */
public final class EventView {

    /** Everything the event page shows. */
    public record Data(Event event, String eventType, Map<Long, String> skillNames,
                       List<EventRegistration> registrations, List<VolunteerAssignment> assignments,
                       Map<Long, String> volunteerNames, String strategyKey,
                       List<VolunteerMatcher.Match> suggestions) {
    }

    private EventView() {
    }

    public static String render(Request request, Data d) {
        Event e = d.event();
        String skills = e.getRequiredSkillIds().isEmpty() ? "None" : e.getRequiredSkillIds().stream()
                .map(id -> "<span class=\"badge\">" + esc(d.skillNames().get(id)) + "</span>")
                .collect(Collectors.joining(" "));
        return Layout.page(request, e.getTitle(), """
                <h1>%s</h1>
                <p class="subtitle">%s - %s (%s) - %s %s</p>
                <div class="toolbar"><a class="btn secondary" href="/records/events/%d/edit">Edit event</a>
                  <a class="btn secondary" href="/events/%d/attendance-report">Attendance report</a> %s
                  <span class="hint">Changing the date, place or status notifies attendees and assigned volunteers (Observer: <code>EventUpdated</code>).</span></div>
                %s
                <div class="panel"><dl class="facts">
                  <dt>Capacity</dt><dd>%d / %d seats taken</dd>
                  <dt>Ticket price</dt><dd>%s</dd>
                  <dt>Skills needed</dt><dd>%s</dd>
                  <dt>Description</dt><dd>%s</dd>
                </dl></div>
                <div class="grid-2">
                  <div><h2>Registrations and attendance</h2>%s
                    <div class="table-wrap"><table><tr><th>Attendee</th><th>Ticket</th><th>Attended</th></tr>%s</table></div>
                  </div>
                  <div><h2>Assigned volunteers</h2>
                    <div class="table-wrap"><table><tr><th>Volunteer</th><th>Matched by</th><th class="num">Score</th><th>Hours</th></tr>%s</table></div>
                    %s
                  </div>
                </div>
                """.formatted(esc(e.getTitle()), esc(d.eventType()), esc(e.startText()), e.weekday(), esc(e.getLocation()),
                Html.badge(e.getStatus()), e.getId(), e.getId(), transitions(e) + reminder(e), stateNote(e), d.registrations().size(), e.getCapacity(),
                e.getTicketPrice().signum() > 0 ? Html.money(e.getTicketPrice()) : "Free", skills,
                esc(e.getDescription().isBlank() ? "-" : e.getDescription()), registrationForm(e) + checkInAll(e, d.registrations()),
                registrations(e, d.registrations()), assignments(d), suggestions(d)));
    }

    /** One button per transition the current state allows (State pattern). */
    private static String transitions(Event e) {
        return e.state().transitions().stream()
                .map(t -> Html.postButton("/events/" + e.getId() + "/state/" + t.action(), t.label(),
                        "cancel".equals(t.action()) ? "danger" : "", "cancel".equals(t.action())
                                ? "Cancel this event? Attendees and volunteers will be told." : ""))
                .collect(Collectors.joining(" "));
    }

    /** Command: SendEventReminderCommand (not undoable: messages cannot be recalled). */
    private static String reminder(Event e) {
        return e.state().isUpcoming()
                ? Html.postButton("/events/" + e.getId() + "/remind", "Send reminder", "secondary",
                        "Send a reminder to every attendee and assigned volunteer?")
                : "";
    }

    /** Command: a MacroCommand of one SetAttendanceCommand per attendee not yet checked in. */
    private static String checkInAll(Event e, List<EventRegistration> registrations) {
        if (!e.state().canCheckIn() || registrations.stream().allMatch(EventRegistration::isAttended)) {
            return "";
        }
        return "<p>" + Html.postButton("/events/" + e.getId() + "/check-in-all", "Mark everyone present",
                "small secondary", "") + "</p>";
    }

    private static String stateNote(Event e) {
        EventState s = e.state();
        return Html.patternNote("State: this event is in <code>" + s.getClass().getSimpleName() + "</code>. "
                + "Registration " + allowed(s.canRegister()) + ", check-in " + allowed(s.canCheckIn())
                + ", volunteer assignment " + allowed(s.canAssignVolunteers()) + ", hours "
                + allowed(s.canLogHours()) + ".");
    }

    private static String allowed(boolean yes) {
        return yes ? "<strong>allowed</strong>" : "not allowed";
    }

    private static String registrationForm(Event e) {
        if (!e.state().canRegister()) {
            return "<p class=\"hint\">Registration is only possible while the event is open for registration.</p>";
        }
        return """
                <form method="post" action="/events/%d/register" class="stacked panel">
                  <label for="attendee_name">Attendee name *</label><input id="attendee_name" type="text" name="attendee_name" required>
                  <label for="attendee_email">Email</label><input id="attendee_email" type="email" name="attendee_email">
                  <label for="attendee_phone">Mobile</label><input id="attendee_phone" type="text" name="attendee_phone">
                  <p style="margin-top:12px"><button type="submit">Register and issue ticket</button></p>
                </form>""".formatted(e.getId());
    }

    private static String registrations(Event e, List<EventRegistration> registrations) {
        boolean checkIn = e.state().canCheckIn();
        return Html.rows(registrations, r -> "<tr><td>" + esc(r.getAttendeeName()) + "<br><span class=\"hint\">"
                + esc(r.getAttendeeEmail().isBlank() ? r.getAttendeePhone() : r.getAttendeeEmail())
                + "</span></td><td><code>" + esc(r.getTicketCode()) + "</code></td><td>"
                + (!checkIn ? Html.yesNo(r.isAttended())
                : "<form class=\"inline-form\" method=\"post\" action=\"/registrations/" + r.getId() + "/attendance\">"
                + "<input type=\"hidden\" name=\"attended\" value=\"" + (r.isAttended() ? "false" : "true") + "\">"
                + Html.yesNo(r.isAttended()) + " <button class=\"small secondary\">"
                + (r.isAttended() ? "Mark absent" : "Check in") + "</button></form>") + "</td></tr>", 3, "No registrations yet.");
    }

    private static String assignments(Data d) {
        boolean hours = d.event().state().canLogHours();
        return Html.rows(d.assignments(), a -> "<tr><td><a href=\"/volunteers/" + a.getVolunteerId() + "\">"
                + esc(d.volunteerNames().get(a.getVolunteerId())) + "</a></td><td>" + esc(a.getMatchStrategy())
                + "</td><td class=\"num\">" + a.getMatchScore() + "</td><td>"
                + (!hours ? (a.getHours().signum() > 0 ? a.getHours().toPlainString() : "-")
                : "<form class=\"inline-form\" method=\"post\" "
                + "action=\"/assignments/" + a.getId() + "/hours\"><input type=\"number\" step=\"0.5\" min=\"0.5\" "
                + "max=\"24\" name=\"hours\" value=\"" + (a.getHours().signum() > 0 ? a.getHours() : "")
                + "\"> <button class=\"small secondary\">Save</button></form>") + "</td></tr>", 4, "Nobody assigned yet.");
    }

    private static String suggestions(Data d) {
        Event e = d.event();
        if (!e.state().canAssignVolunteers()) {
            return "";
        }
        String options = VolunteerMatcher.STRATEGIES.values().stream()
                .map(s -> "<option value=\"" + s.key() + "\"" + (s.key().equals(d.strategyKey()) ? " selected" : "")
                        + ">" + esc(s.label()) + "</option>").collect(Collectors.joining());
        String rows = Html.rows(d.suggestions(), m -> "<tr><td>" + esc(m.volunteer().getFullName())
                + "</td><td class=\"num\">" + m.score() + "</td><td class=\"hint\">" + esc(String.join("; ", m.reasons()))
                + "</td><td><form class=\"inline-form\" method=\"post\" action=\"/events/" + e.getId() + "/assign\">"
                + "<input type=\"hidden\" name=\"volunteer_id\" value=\"" + m.volunteer().getId() + "\">"
                + "<input type=\"hidden\" name=\"strategy\" value=\"" + esc(d.strategyKey()) + "\">"
                + "<button class=\"small\">Assign</button></form></td></tr>", 4, "No matching volunteer with this strategy.");
        return """
                <h2>Suggested volunteers</h2>
                %s
                <form method="get" class="toolbar"><label for="strategy">Matching strategy</label>
                  <select id="strategy" name="strategy" onchange="this.form.submit()">%s</select>
                  <noscript><button class="small">Apply</button></noscript></form>
                <div class="table-wrap"><table><tr><th>Volunteer</th><th class="num">Score</th><th>Why</th><th></th></tr>%s</table></div>
                """.formatted(Html.patternNote("Strategy: <code>VolunteerMatcher</code> ranks volunteers with the "
                + "selected <code>" + MatchingStrategy.class.getSimpleName() + "</code>."), options, rows);
    }
}
