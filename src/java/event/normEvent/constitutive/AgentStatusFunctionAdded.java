package event.normEvent.constitutive;

import event.normEvent.StatusFunctionEvent;
import sai.main.lang.semantics.statusFunction.AgentStatusFunction;
import sai.main.lang.semantics.statusFunction.StateStatusFunction;

public class AgentStatusFunctionAdded extends StatusFunctionEvent {

    private final String agent;

    public AgentStatusFunctionAdded(String assignee, AgentStatusFunction statusFunction) {
        super(assignee, statusFunction);
        this.agent = statusFunction.getId().toString();
    }

    @Override
    public String logEvent() {
        return "Agent status function " + getStatusFunctionInfo().getId() + " " + this.agent + " added and assigned to " + getStatusFunctionInfo().getAssignee();
    }
}

