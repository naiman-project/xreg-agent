package event.normEvent;

import event.Event;
import event.eventInfo.NormInfo;
import npl.NormInstance;

/**
 * An abstract class representing an event related to a norm instance.
 */
public abstract class NormEvent implements Event {

    protected final NormInfo normInfo;

    /**
     * Creates an instance of {@link NormEvent}.
     * @param norm the {@link NormInstance} from which the event is generated
     */
    public NormEvent(NormInstance norm) {
        this.normInfo = new NormInfo(norm);
    }

    /**
     * Returns the norm information associated with the event.
     * @return the norm info
     */
    public NormInfo getNormInfo() {
        return normInfo;
    }

    @Override
    public String logEvent() {
        return normInfo.getNormType() + " " + normInfo.getNormId() + " [" + normInfo.getState() + "]";
    }
}
