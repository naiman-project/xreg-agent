package event.normEvent.constitutive;

import event.normEvent.StatusFunctionEvent;
import sai.main.lang.semantics.statusFunction.StateStatusFunction;

public class StateStatusFunctionAdded extends StatusFunctionEvent {

    private final String state;

    public StateStatusFunctionAdded(String assignee, StateStatusFunction statusFunction) {
        super(assignee, statusFunction);
        this.state = statusFunction.getState().toString();
    }

    @Override
    public String logEvent() {
        return "State status function " + getStatusFunctionInfo().getId() + " " + this.state + " added and assigned to " + getStatusFunctionInfo().getAssignee();
    }
}
