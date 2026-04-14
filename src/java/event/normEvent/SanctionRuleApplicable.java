
package event.normEvent;

import event.Event;
import event.eventInfo.SanctionInfo;

/**
 * Event representing a sanction rule being evaluated for a norm.
 */
public class SanctionRuleApplicable implements Event {

    private final SanctionInfo sanctionInfo;

    public SanctionRuleApplicable(SanctionInfo sanctionInfo) {
        this.sanctionInfo = sanctionInfo;
    }

    public SanctionInfo getSanctionInfo() {
        return sanctionInfo;
    }

    @Override
    public String logEvent() {
        return "Sanction rule applicable norm " + sanctionInfo.getNormId()
                + " triggered on: " + sanctionInfo.getEventType()
                + " sanction: " + sanctionInfo.getSanction()
                + sanctionInfo.getApplicableCondition().map(c -> " applicable condition: " + c).orElse("");
    }
}

