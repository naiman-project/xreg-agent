package event.normEvent.prohibition;

import event.normEvent.NormEvent;
import npl.NormInstance;

/**
 * A norm event representing a prohibition that has become inactive.
 * Triggered when the maintenance condition (¬r) no longer holds.
 */
public class ProhibitionInactivated extends NormEvent {

    /**
     * Creates an instance of {@link ProhibitionInactivated}.
     * @param norm the inactive prohibition norm instance
     */
    public ProhibitionInactivated(NormInstance norm) {
        super(norm);
    }

    @Override
    public String logEvent() {
        return "Prohibition " + normInfo.getNormId() + " inactivated maintenance condition no longer holds for agent " + normInfo.getAgent()
                + normInfo.getMaintenanceCondition().map(c -> " condition was: " + c).orElse("")
                + normInfo.getTimeDeadline().map(d -> " time deadline: " + d).orElse("")
                + normInfo.getStateDeadline().map(d -> " state deadline: " + d).orElse("")
                + (normInfo.getIfInactiveSanctions().isEmpty() ? "" : " sanctions: " + normInfo.getIfInactiveSanctions());
    }
}
