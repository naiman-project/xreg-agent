package event.normEvent.constitutive;

import event.normEvent.StatusFunctionEvent;
import sai.main.lang.semantics.statusFunction.AgentStatusFunction;

public class AgentStatusFunctionSuppressed extends StatusFunctionEvent {

    private final String agent;

    public AgentStatusFunctionSuppressed(String assignee, AgentStatusFunction statusFunction) {
        super(assignee, statusFunction);
        this.agent = statusFunction.getId().toString();
    }

    @Override
    public String logEvent() {
        return "Agent status function " + getStatusFunctionInfo().getId() + " " + this.agent + " suppressed from the assignee " + getStatusFunctionInfo().getAssignee();
    }
}

