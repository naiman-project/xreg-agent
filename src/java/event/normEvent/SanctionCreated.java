package event.normEvent;

import event.Event;
import event.eventInfo.SanctionInfo;

/**
 * Event representing a sanction belief being added to the agent's belief base.
 */
public class SanctionCreated implements Event {

    private final SanctionInfo sanctionInfo;

    public SanctionCreated(SanctionInfo sanctionInfo) {
        this.sanctionInfo = sanctionInfo;
    }

    public SanctionInfo getSanctionInfo() {
        return sanctionInfo;
    }

    @Override
    public String logEvent() {
        String belief = sanctionInfo.getConsequence().orElse(sanctionInfo.getSanction());
        return "Sanction created belief added to belief base: " + belief;
    }
}
