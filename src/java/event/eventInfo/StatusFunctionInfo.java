package event.eventInfo;

public class StatusFunctionInfo {

    private final String id;

    private final String assignee;

    /**
     * Creates a new instance of {@link StatusFunctionInfo} with the given id and assignee.
     * @param id the identifier of the status function
     * @param assignee the agent assigned to the status function
     */
    public StatusFunctionInfo(String id, String assignee) {
        this.id = id;
        this.assignee = assignee;
    }

    /**
     * Returns the identifier of the status function.
     * @return the id
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the agent assigned to the status function.
     * @return the assignee
     */
    public String getAssignee() {
        return assignee;
    }
}
