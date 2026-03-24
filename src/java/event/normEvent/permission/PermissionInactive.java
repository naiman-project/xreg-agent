package event.normEvent.permission;

import event.normEvent.NormEvent;
import npl.NormInstance;

/**
 * A norm event representing a permission that has become inactive.
 * Triggered when the deadline passes, maintenance condition (¬r) no longer holds, or aim (g) is achieved.
 */
public class PermissionInactive extends NormEvent {

    /**
     * Creates an instance of {@link PermissionInactive}.
     * @param norm the inactive permission norm instance
     */
    public PermissionInactive(NormInstance norm) {
        super(norm);
    }

    @Override
    public String logEvent() {
        return "Permission " + normInfo.getNormId() + " inactive — expired or condition no longer holds for agent " + normInfo.getAgent()
                + normInfo.getMaintenanceCondition().map(c -> " — condition was: " + c).orElse("")
                + normInfo.getTimeDeadline().map(d -> " — time deadline: " + d).orElse("")
                + normInfo.getStateDeadline().map(d -> " — state deadline: " + d).orElse("")
                + (normInfo.getIfInactiveSanctions().isEmpty() ? "" : " — sanctions: " + normInfo.getIfInactiveSanctions());
    }
}
