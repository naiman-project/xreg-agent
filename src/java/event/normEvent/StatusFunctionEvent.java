package event.normEvent;

import event.Event;
import event.eventInfo.StatusFunctionInfo;
import sai.main.lang.semantics.statusFunction.StatusFunction;

public class StatusFunctionEvent implements Event {

    protected final StatusFunctionInfo statusFunctionInfo;

    public StatusFunctionEvent(String assignee, StatusFunction statusFunction) {
        this.statusFunctionInfo = new StatusFunctionInfo(statusFunction.getId().toString(), assignee);
    }

    public StatusFunctionInfo getStatusFunctionInfo() {
        return statusFunctionInfo;
    }

    @Override
    public String logEvent() {
        return "Status Function Created: " + statusFunctionInfo.getId() + " assigned to " + statusFunctionInfo.getAssignee();
    }
}
