package event.normEvent.permission;

import event.normEvent.NormEvent;
import npl.NormInstance;

/**
 * A norm event representing a permission that has been activated.
 * Triggered when the activation condition (ø) becomes true.
 */
public class PermissionActivated extends NormEvent {

    /**
     * Creates an instance of {@link PermissionActivated}.
     * @param norm the activated permission norm instance
     */
    public PermissionActivated(NormInstance norm) {
        super(norm);
    }

    @Override
    public String logEvent() {
        return "Permission " + normInfo.getNormId() + " activated — agent " + normInfo.getAgent() + " allowed to: " + normInfo.getAim()
                + normInfo.getActivationCondition().map(c -> " — when: " + c).orElse("")
                + normInfo.getTimeDeadline().map(d -> " — time deadline: " + d).orElse("")
                + normInfo.getStateDeadline().map(d -> " — state deadline: " + d).orElse("");
    }
}
