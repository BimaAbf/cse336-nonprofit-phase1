package nonprofit.patterns.decorator.interfaces;

import java.util.Map;

import nonprofit.patterns.decorator.classes.RenderedMessage;

/**
 * PATTERN: Decorator | ROLE: Component interface
 * WHY: the same thank-you text needs different extras depending on who receives it and how
 *      (branding for donors, a signature from the right team, an unsubscribe line where
 *      consent rules require it). Decorators wrap a Message and are themselves
 *      Messages, so a communication strategy stacks exactly the extras it wants at run time
 *      instead of needing one subclass per combination.
 */
public interface Message {

    RenderedMessage render();

    /** Standard topic such as "thank_you", or "announcement" for free text. */
    String topic();

    /** Values for the {placeholders} of the topic's templates. */
    Map<String, String> context();
}
