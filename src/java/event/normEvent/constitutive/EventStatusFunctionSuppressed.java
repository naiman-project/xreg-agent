package event.normEvent.constitutive;

import event.normEvent.StatusFunctionEvent;
import sai.main.lang.semantics.statusFunction.AgentStatusFunction;
import sai.main.lang.semantics.statusFunction.EventStatusFunction;

public class EventStatusFunctionSuppressed extends StatusFunctionEvent {

    private final String event;
    private final String agent;

    public EventStatusFunctionSuppressed(String assignee, EventStatusFunction sf, AgentStatusFunction agent) {
        super(assignee, sf);
        this.event = sf.getEvent().toString();
        this.agent = agent.getId().toString();
    }

    @Override
    public String logEvent() {
        return "Event status function " + getStatusFunctionInfo().getId() + " " + this.event + " from the agent " + agent + getStatusFunctionInfo().getAssignee();
    }
}