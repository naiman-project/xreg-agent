package event.normEvent.obligation;

import event.normEvent.NormEvent;
import npl.NormInstance;

/**
 * A norm event representing an obligation that has been fulfilled.
 * Triggered when the aim (g) is achieved before the deadline.
 */
public class ObligationFulfilled extends NormEvent {

    /**
     * Creates an instance of {@link ObligationFulfilled}.
     * @param norm the fulfilled obligation norm instance
     */
    public ObligationFulfilled(NormInstance norm) {
        super(norm);
    }

    @Override
    public String logEvent() {
        return "Obligation " + normInfo.getNormId() + " fulfilled — agent " + normInfo.getAgent() + " achieved: " + normInfo.getAim()
                + normInfo.getTimeDeadline().map(d -> " — before time deadline: " + d).orElse("")
                + normInfo.getStateDeadline().map(d -> " — before state deadline: " + d).orElse("")
                + (normInfo.getIfFulfilledSanctions().isEmpty() ? "" : " — sanctions: " + normInfo.getIfFulfilledSanctions());
    }
}
