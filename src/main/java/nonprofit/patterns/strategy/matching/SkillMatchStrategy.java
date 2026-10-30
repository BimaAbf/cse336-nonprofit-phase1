package nonprofit.patterns.strategy.matching;

import nonprofit.model.Event;
import nonprofit.model.Volunteer;

/** Percentage of the required skills the volunteer has. */
// PATTERN: Strategy | ROLE: ConcreteStrategy
public class SkillMatchStrategy implements MatchingStrategy {
    public int score(Volunteer v, Event e) {
        if (e.requiredSkills == null || e.requiredSkills.trim().length() == 0) {
            return 100;
        }
        String[] required = e.requiredSkills.split(",");
        String have = "," + v.skills.replace(" ", "") + ",";
        int matched = 0;
        for (int i = 0; i < required.length; i++) {
            if (have.contains("," + required[i].trim() + ",")) {
                matched++;
            }
        }
        return matched * 100 / required.length;
    }

    public String name() {
        return "Skills";
    }
}
