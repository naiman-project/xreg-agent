package event.normEvent.obligation;

import event.normEvent.NormEvent;
import npl.NormInstance;

/**
 * A norm event representing an obligation that has been active.
 * Triggered when the activation condition (ø) becomes true.
 */
public class ObligationActive extends NormEvent {

    /**
     * Creates an instance of {@link ObligationActive}.
     * @param norm the active obligation norm instance
     */
    public ObligationActive(NormInstance norm) {
        super(norm);
    }

    @Override
    public String logEvent() {
        return "Obligation " + normInfo.getNormId() + " active agent " + normInfo.getAgent() + " must achieve: " + normInfo.getAim()
                + normInfo.getActivationCondition().map(c -> " when: " + c).orElse("")
                + normInfo.getTimeDeadline().map(d -> " time deadline: " + d).orElse("")
                + normInfo.getStateDeadline().map(d -> " state deadline: " + d).orElse("");
    }
}
