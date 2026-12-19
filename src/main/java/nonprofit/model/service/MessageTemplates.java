package nonprofit.model.service;

import java.util.Map;

/**
 * English subject and body of the standard messages. The Arabic versions live next to the
 * decorator that uses them (patterns/decorator/ArabicPhrasebook.java) with the same placeholders.
 */
public final class MessageTemplates {

    static final Map<String, String[]> TEMPLATES = Map.of(
            "thank_you", new String[] {"Thank you for your donation",
                "Dear {name},\nThank you for your generous donation of {amount}. "
                        + "Your gift makes a real difference."},
            "ticket_confirmation", new String[] {"Registration confirmed: {event}",
                "Hello {name},\nYou are registered for {event} on {date}. Your ticket code is {ticket}."},
            "event_update", new String[] {"Update: {event}",
                "Hello {name},\nThe details of {event} have changed: {changes}."},
            "assignment", new String[] {"Volunteer assignment: {event}",
                "Hello {name},\nYou have been selected to volunteer at {event} on {date}. "
                        + "Thank you for giving your time."},
            "event_reminder", new String[] {"Reminder: {event}",
                "Hello {name},\nThis is a reminder that {event} takes place on {date} at {location}. "
                        + "We look forward to seeing you."},
            "distribution", new String[] {"Aid received",
                "Hello {name},\nThis confirms you received {quantity} x {item}. "
                        + "We wish you and your family well."});

    private MessageTemplates() {
    }
}
