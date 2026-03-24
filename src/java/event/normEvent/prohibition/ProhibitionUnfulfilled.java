package event.normEvent.prohibition;

import event.normEvent.NormEvent;
import npl.NormInstance;

/**
 * A norm event representing a prohibition that has been violated.
 * Triggered when the prohibited aim (g) is performed by the agent.
 */
public class ProhibitionUnfulfilled extends NormEvent {

    /**
     * Creates an instance of {@link ProhibitionUnfulfilled}.
     * @param norm the unfulfilled prohibition norm instance
     */
    public ProhibitionUnfulfilled(NormInstance norm) {
        super(norm);
    }

    @Override
    public String logEvent() {
        return "Prohibition " + normInfo.getNormId() + " unfulfilled — agent " + normInfo.getAgent() + " performed prohibited action: " + normInfo.getAim()
                + normInfo.getActivationCondition().map(c -> " — when: " + c).orElse("")
                + normInfo.getTimeDeadline().map(d -> " — time deadline was: " + d).orElse("")
                + normInfo.getStateDeadline().map(d -> " — state deadline was: " + d).orElse("")
                + (normInfo.getIfUnfulfilledSanctions().isEmpty() ? "" : " — sanctions: " + normInfo.getIfUnfulfilledSanctions());
    }
}

