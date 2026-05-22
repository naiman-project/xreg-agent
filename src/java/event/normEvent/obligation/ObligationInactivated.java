package event.normEvent.obligation;

import event.normEvent.NormEvent;
import npl.NormInstance;

/**
 * A norm event representing an obligation that has become inactive.
 * Triggered when the maintenance condition (¬r) no longer holds.
 */
public class ObligationInactivated extends NormEvent {

    /**
     * Creates an instance of {@link ObligationInactivated}.
     * @param norm the inactive obligation norm instance
     */
    public ObligationInactivated(NormInstance norm) {
        super(norm);
    }

    @Override
    public String logEvent() {
        return "Obligation " + normInfo.getNormId() + " inactivated maintenance condition no longer holds for agent " + normInfo.getAgent()
                + normInfo.getMaintenanceCondition().map(c -> " condition was: " + c).orElse("")
                + normInfo.getTimeDeadline().map(d -> " time deadline: " + d).orElse("")
                + normInfo.getStateDeadline().map(d -> " state deadline: " + d).orElse("")
                + (normInfo.getIfInactiveSanctions().isEmpty() ? "" : " sanctions: " + normInfo.getIfInactiveSanctions());
    }
}
