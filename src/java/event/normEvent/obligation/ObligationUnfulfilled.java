package event.normEvent.obligation;

import event.normEvent.NormEvent;
import npl.NormInstance;

/**
 * A norm event representing an obligation that has not been fulfilled.
 * Triggered when the deadline (d) passes without the aim being achieved.
 */
public class ObligationUnfulfilled extends NormEvent {

    /**
     * Creates an instance of {@link ObligationUnfulfilled}.
     * @param norm the unfulfilled obligation norm instance
     */
    public ObligationUnfulfilled(NormInstance norm) {
        super(norm);
    }

    @Override
    public String logEvent() {
        return "Obligation " + normInfo.getNormId() + " unfulfilled — agent " + normInfo.getAgent() + " failed to achieve: " + normInfo.getAim() + " before deadline";
    }
}
