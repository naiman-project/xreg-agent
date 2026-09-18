package event.normEvent.constitutive;

import event.normEvent.StatusFunctionEvent;
import sai.main.lang.semantics.statusFunction.StateStatusFunction;

public class StateStatusFunctionSuppressed extends StatusFunctionEvent {

    private final String state;

    public StateStatusFunctionSuppressed(String assignee, StateStatusFunction statusFunction) {
        super(assignee, statusFunction);
        this.state = statusFunction.getState().toString();
    }

    @Override
    public String logEvent() {
        return "State status function " + getStatusFunctionInfo().getId() + " " + this.state + " suppressed from the assignee " + getStatusFunctionInfo().getAssignee();
    }
}
