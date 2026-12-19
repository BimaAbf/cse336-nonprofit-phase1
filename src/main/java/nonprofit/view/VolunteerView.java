package nonprofit.view;

import static nonprofit.view.Html.esc;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import nonprofit.controller.Request;
import nonprofit.model.Event;
import nonprofit.model.Volunteer;
import nonprofit.model.VolunteerAssignment;

/** One volunteer: profile, skills, assignments and total hours. */
public final class VolunteerView {

    private VolunteerView() {
    }

    public static String render(Request request, Volunteer v, Map<Long, String> skillNames,
                                List<VolunteerAssignment> assignments, Map<Long, Event> events, BigDecimal totalHours,
                                boolean certificate) {
        String skills = v.getSkillIds().isEmpty() ? "-" : v.getSkillIds().stream()
                .map(id -> "<span class=\"badge\">" + esc(skillNames.get(id)) + "</span>").collect(Collectors.joining(" "));
        String rows = Html.rows(assignments, a -> {
            Event e = events.get(a.getEventId());
            return "<tr><td><a href=\"/events/" + e.getId() + "\">" + esc(e.getTitle()) + "</a></td><td>"
                    + esc(e.startText()) + "</td><td>" + esc(a.getMatchStrategy()) + "</td><td class=\"num\">"
                    + a.getHours() + "</td></tr>";
        }, 4, "No assignments yet. Assign volunteers from an event page.");
        return Layout.page(request, v.getFullName(), """
                <h1>%s</h1>
                <p class="subtitle">%s volunteer since %s</p>
                <div class="toolbar"><a class="btn secondary" href="/records/volunteers/%d/edit">Edit volunteer</a> %s</div>
                <div class="panel"><dl class="facts">
                  <dt>Skills</dt><dd>%s</dd>
                  <dt>Available on</dt><dd>%s</dd>
                  <dt>Contact</dt><dd>%s / %s</dd>
                  <dt>Language</dt><dd>%s</dd>
                  <dt>Total hours</dt><dd><strong>%s</strong></dd>
                </dl></div>
                <h2>Assignments</h2>
                <div class="table-wrap"><table><tr><th>Event</th><th>Date</th><th>Matched by</th><th class="num">Hours</th></tr>%s</table></div>
                """.formatted(esc(v.getFullName()), Html.badge(v.getStatus()), v.getCreatedAt().toLocalDate(), v.getId(),
                certificate ? "<a class=\"btn\" href=\"/volunteers/" + v.getId() + "/certificate\">Print certificate</a>"
                        : "<span class=\"hint\">A certificate is available once hours are logged on a completed event.</span>",
                skills, esc(v.getAvailability().isBlank() ? "-" : v.getAvailability()), esc(v.getEmail()), esc(v.getPhone()),
                "ar".equals(v.getPreferredLanguage()) ? "Arabic" : "English", totalHours, rows));
    }
}
