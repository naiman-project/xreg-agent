package event.normEvent.obligation;

import event.normEvent.NormEvent;
import npl.NormInstance;

/**
 * A norm event representing an obligation that has been activated.
 * Triggered when the activation condition (ø) becomes true.
 */
public class ObligationActivated extends NormEvent {

    /**
     * Creates an instance of {@link ObligationActivated}.
     * @param norm the activated obligation norm instance
     */
    public ObligationActivated(NormInstance norm) {
        super(norm);
    }

    @Override
    public String logEvent() {
        return "Obligation " + normInfo.getNormId() + " activated — agent " + normInfo.getAgent() + " must achieve: " + normInfo.getAim()
                + normInfo.getActivationCondition().map(c -> " — when: " + c).orElse("")
                + normInfo.getTimeDeadline().map(d -> " — time deadline: " + d).orElse("")
                + normInfo.getStateDeadline().map(d -> " — state deadline: " + d).orElse("");
    }
}
