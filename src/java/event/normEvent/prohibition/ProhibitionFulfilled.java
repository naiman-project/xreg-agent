package event.normEvent.prohibition;

import event.normEvent.NormEvent;
import npl.NormInstance;

/**
 * A norm event representing a prohibition that has been fulfilled.
 * Triggered when the deadline (d) passes without the prohibited action being performed.
 */
public class ProhibitionFulfilled extends NormEvent {

    /**
     * Creates an instance of {@link ProhibitionFulfilled}.
     * @param norm the fulfilled prohibition norm instance
     */
    public ProhibitionFulfilled(NormInstance norm) {
        super(norm);
    }

    @Override
    public String logEvent() {
        return "Prohibition " + normInfo.getNormId() + " fulfilled — agent " + normInfo.getAgent() + " did not perform: " + normInfo.getAim()
                + normInfo.getTimeDeadline().map(d -> " — before time deadline: " + d).orElse("")
                + normInfo.getStateDeadline().map(d -> " — before state deadline: " + d).orElse("")
                + (normInfo.getIfFulfilledSanctions().isEmpty() ? "" : " — sanctions: " + normInfo.getIfFulfilledSanctions());
    }
}
