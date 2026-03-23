package event.normEvent.prohibition;

import event.normEvent.NormEvent;
import npl.NormInstance;

/**
 * A norm event representing a prohibition that has been activated.
 * Triggered when the activation condition (ø) becomes true.
 */
public class ProhibitionActivated extends NormEvent {

    /**
     * Creates an instance of {@link ProhibitionActivated}.
     * @param norm the activated prohibition norm instance
     */
    public ProhibitionActivated(NormInstance norm) {
        super(norm);
    }

    @Override
    public String logEvent() {
        return "Prohibition " + normInfo.getNormId() + " activated — agent " + normInfo.getAgent() + " must not: " + normInfo.getAim()
                + normInfo.getActivationCondition().map(c -> " — when: " + c).orElse("")
                + normInfo.getTimeDeadline().map(d -> " — time deadline: " + d).orElse("")
                + normInfo.getStateDeadline().map(d -> " — state deadline: " + d).orElse("");
    }
}
