package event.normEvent.constitutive;

import event.normEvent.StatusFunctionEvent;
import jason.asSyntax.Atom;
import sai.main.lang.semantics.statusFunction.EventStatusFunction;
import sai.main.lang.semantics.statusFunction.StateStatusFunction;

public class EventStatusFunctionAdded extends StatusFunctionEvent {

    private final String event;
    private final String agent;

    public EventStatusFunctionAdded(String assignee, EventStatusFunction statusFunction, Atom agent) {
        super(assignee, statusFunction);
        this.event = statusFunction.getEvent().toString();
        this.agent = agent.toString();
    }

    @Override
    public String logEvent() {
        return "Event status function " + getStatusFunctionInfo().getId() + " " + this.event + " added from the agent " + this.agent + "and assigned to " + getStatusFunctionInfo().getAssignee();
    }
}