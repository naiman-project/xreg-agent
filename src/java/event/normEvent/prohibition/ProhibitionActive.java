package event.normEvent.prohibition;

import event.normEvent.NormEvent;
import npl.NormInstance;

/**
 * A norm event representing a prohibition that has been active.
 * Triggered when the activation condition (ø) becomes true.
 */
public class ProhibitionActive extends NormEvent {

    /**
     * Creates an instance of {@link ProhibitionActive}.
     * @param norm the active prohibition norm instance
     */
    public ProhibitionActive(NormInstance norm) {
        super(norm);
    }

    @Override
    public String logEvent() {
        return "Prohibition " + normInfo.getNormId() + " active agent " + normInfo.getAgent() + " must not: " + normInfo.getAim()
                + normInfo.getActivationCondition().map(c -> " when: " + c).orElse("")
                + normInfo.getTimeDeadline().map(d -> " time deadline: " + d).orElse("")
                + normInfo.getStateDeadline().map(d -> " state deadline: " + d).orElse("");
    }
}
