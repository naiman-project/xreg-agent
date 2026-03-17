package event.eventInfo;

import npl.NormInstance;

import java.util.Optional;

/**
 * A class that saves the relevant information about a norm instance.
 */
public class NormInfo {

    private final String normId;
    private final String normType;
    private final String agent;
    private final String aim;
    private final String state;
    private final Optional<String> maintenanceCondition;

    /**
     * Creates a new instance of {@link NormInfo} from the given norm instance.
     * @param norm the {@link NormInstance} from which the information is to be extracted
     */
    public NormInfo(NormInstance norm) {
        this.normId = norm.getNorm() != null ? norm.getNorm().toString() : "";
        this.agent = norm.getAg() != null ? norm.getAg().toString() : "";
        this.aim = norm.getAim() != null ? norm.getAim().toString() : "";
        this.state = norm.getState() != null ? norm.getState().toString() : "";
        this.maintenanceCondition = norm.getMaintenanceCondition() != null
                ? Optional.of(norm.getMaintenanceCondition().toString())
                : Optional.empty();

        if (norm.isObligation()) {
            this.normType = "obligation";
        } else if (norm.isProhibition()) {
            this.normType = "prohibition";
        } else if (norm.isPermission()) {
            this.normType = "permission";
        } else {
            this.normType = "unknown";
        }
    }

    /**
     * Retrieves the norm identifier.
     * @return norm id
     */
    public String getNormId() {
        return normId;
    }

    /**
     * Retrieves the norm type: obligation, prohibition, or permission.
     * @return norm type
     */
    public String getNormType() {
        return normType;
    }

    /**
     * Retrieves the agent targeted by the norm.
     * @return agent name
     */
    public String getAgent() {
        return agent;
    }

    /**
     * Retrieves the aim (action/goal) of the norm.
     * @return norm aim
     */
    public String getAim() {
        return aim;
    }

    /**
     * Retrieves the current state of the norm instance.
     * @return norm state
     */
    public String getState() {
        return state;
    }

    /**
     * Retrieves the maintenance condition of the norm, if present.
     * @return an optional of the maintenance condition
     */
    public Optional<String> getMaintenanceCondition() {
        return maintenanceCondition;
    }

    @Override
    public String toString() {
        StringBuilder out = new StringBuilder();
        out.append(normType).append("(").append(normId).append(") ");
        out.append("agent: ").append(agent);
        out.append(" aim: ").append(aim);
        out.append(" [").append(state).append("]");
        maintenanceCondition.ifPresent(c -> out.append(" while: ").append(c));
        return out.toString();
    }
}
