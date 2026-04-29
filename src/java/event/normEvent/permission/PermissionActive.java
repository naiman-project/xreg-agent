package event.normEvent.permission;

import event.normEvent.NormEvent;
import npl.NormInstance;

/**
 * A norm event representing a permission that has been active.
 * Triggered when the activation condition (ø) becomes true.
 */
public class PermissionActive extends NormEvent {

    /**
     * Creates an instance of {@link PermissionActive}.
     * @param norm the active permission norm instance
     */
    public PermissionActive(NormInstance norm) {
        super(norm);
    }

    @Override
    public String logEvent() {
        return "Permission " + normInfo.getNormId() + " active agent " + normInfo.getAgent() + " allowed to: " + normInfo.getAim()
                + normInfo.getActivationCondition().map(c -> " when: " + c).orElse("")
                + normInfo.getTimeDeadline().map(d -> " time deadline: " + d).orElse("")
                + normInfo.getStateDeadline().map(d -> " state deadline: " + d).orElse("");
    }
}
