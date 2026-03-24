package event.normEvent;

import event.Event;
import jason.asSyntax.Literal;
import npl.NPLInterpreter;

/**
 * An event representing a sanction applied by the NPL engine.
 * Triggered via {@link npl.NormativeListener#sanction(String, NPLInterpreter.EventType, Literal)}
 * when a norm reaches a final state (fulfilled, unfulfilled, or inactive) that has an associated sanction.
 */
public class SanctionApplied implements Event {

    private final String normId;
    private final NPLInterpreter.EventType eventType;
    private final Literal sanction;

    /**
     * Creates an instance of {@link SanctionApplied}.
     * @param normId   the id of the norm that triggered the sanction
     * @param event    the NPL event type that caused the sanction (fulfilled, unfulfilled, inactive)
     * @param sanction the sanction literal applied by the norm engine
     */
    public SanctionApplied(String normId, NPLInterpreter.EventType event, Literal sanction) {
        this.normId = normId != null ? normId : "";
        this.eventType = event;
        this.sanction = sanction;
    }

    /**
     * Retrieves the id of the norm that triggered the sanction.
     * @return norm id
     */
    public String getNormId() {
        return normId;
    }

    /**
     * Retrieves the NPL event type that caused the sanction.
     * @return event type (fulfilled, unfulfilled, or inactive)
     */
    public NPLInterpreter.EventType getEventType() {
        return eventType;
    }

    /**
     * Retrieves the sanction literal applied by the norm engine.
     * @return sanction literal
     */
    public Literal getSanction() {
        return sanction;
    }

    @Override
    public String logEvent() {
        return "Sanction applied — norm " + normId
                + " triggered on: " + (eventType != null ? eventType : "")
                + " — sanction: " + (sanction != null ? sanction : "");
    }
}
