package event.normEvent.permission;

import event.normEvent.NormEvent;
import npl.NormInstance;

/**
 * A norm event representing a permission that has become in .
 * Triggered when the deadline passes, maintenance condition (¬r) no longer holds, or aim (g) is achieved.
 */
public class PermissionInactivated extends NormEvent {

    /**
     * Creates an instance of {@link PermissionInactivated}.
     * @param norm the inactive permission norm instance
     */
    public PermissionInactivated(NormInstance norm) {
        super(norm);
    }

    @Override
    public String logEvent() {
        return "Permission " + normInfo.getNormId() + " inactivated expired or condition no longer holds for agent " + normInfo.getAgent()
                + normInfo.getMaintenanceCondition().map(c -> " condition was: " + c).orElse("")
                + normInfo.getTimeDeadline().map(d -> " time deadline: " + d).orElse("")
                + normInfo.getStateDeadline().map(d -> " state deadline: " + d).orElse("")
                + (normInfo.getIfInactiveSanctions().isEmpty() ? "" : " sanctions: " + normInfo.getIfInactiveSanctions());
    }
}
