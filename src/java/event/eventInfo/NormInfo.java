package event.eventInfo;

import jason.asSyntax.Literal;
import jason.asSyntax.LogicalFormula;
import npl.NormInstance;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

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
    private final Optional<String> activationCondition;
    private final Optional<String> timeDeadline;
    private final Optional<String> stateDeadline;
    private final List<String> ifFulfilledSanctions;
    private final List<String> ifUnfulfilledSanctions;
    private final List<String> ifInactiveSanctions;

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

        // activation condition comes directly from INorm.getCondition() — no string parsing needed
        LogicalFormula condition = norm.getNorm() != null ? norm.getNorm().getCondition() : null;
        this.activationCondition = condition != null
                ? Optional.of(condition.toString())
                : Optional.empty();

        // getTimeDeadline() returns long (0 means no deadline set)
        this.timeDeadline = norm.getTimeDeadline() > 0
                ? Optional.of(String.valueOf(norm.getTimeDeadline()))
                : Optional.empty();

        // state-based deadline — a belief/condition that ends the norm
        this.stateDeadline = norm.getStateDeadline() != null
                ? Optional.of(norm.getStateDeadline().toString())
                : Optional.empty();

        // sanctions
        List<Literal> fulfilled = norm.getNorm() != null ? norm.getNorm().ifFulfilledSanction() : null;
        this.ifFulfilledSanctions = fulfilled != null
                ? fulfilled.stream().map(Literal::toString).collect(Collectors.toList())
                : List.of();

        List<Literal> unfulfilled = norm.getNorm() != null ? norm.getNorm().ifUnfulfilledSanction() : null;
        this.ifUnfulfilledSanctions = unfulfilled != null
                ? unfulfilled.stream().map(Literal::toString).collect(Collectors.toList())
                : List.of();

        List<Literal> inactive = norm.getNorm() != null ? norm.getNorm().ifInactiveSanction() : null;
        this.ifInactiveSanctions = inactive != null
                ? inactive.stream().map(Literal::toString).collect(Collectors.toList())
                : List.of();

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

    /**
     * Retrieves the activation condition of the norm, if present.
     * Comes directly from INorm.getCondition() — no string parsing needed.
     * @return an optional of the activation condition
     */
    public Optional<String> getActivationCondition() {
        return activationCondition;
    }

    /**
     * Retrieves the time-based deadline of the norm, if present.
     * @return an optional of the time deadline (epoch millis as string)
     */
    public Optional<String> getTimeDeadline() {
        return timeDeadline;
    }

    /**
     * Retrieves the state-based deadline of the norm, if present.
     * @return an optional of the state deadline
     */
    public Optional<String> getStateDeadline() {
        return stateDeadline;
    }

    /**
     * Retrieves the sanctions applied when the norm is fulfilled.
     * @return list of fulfilled sanctions (empty if none)
     */
    public List<String> getIfFulfilledSanctions() {
        return ifFulfilledSanctions;
    }

    /**
     * Retrieves the sanctions applied when the norm is unfulfilled/violated.
     * @return list of unfulfilled sanctions (empty if none)
     */
    public List<String> getIfUnfulfilledSanctions() {
        return ifUnfulfilledSanctions;
    }

    /**
     * Retrieves the sanctions applied when the maintenance condition fails (inactive).
     * @return list of inactive sanctions (empty if none)
     */
    public List<String> getIfInactiveSanctions() {
        return ifInactiveSanctions;
    }

    @Override
    public String toString() {
        StringBuilder out = new StringBuilder();
        out.append(normType).append("(").append(normId).append(") ");
        out.append("agent: ").append(agent);
        out.append(" aim: ").append(aim);
        out.append(" [").append(state).append("]");
        maintenanceCondition.ifPresent(c -> out.append(" while: ").append(c));
        activationCondition.ifPresent(c -> out.append(" when: ").append(c));
        timeDeadline.ifPresent(d -> out.append(" time deadline: ").append(d));
        stateDeadline.ifPresent(d -> out.append(" state deadline: ").append(d));
        if (!ifFulfilledSanctions.isEmpty()) out.append(" if fulfilled: ").append(ifFulfilledSanctions);
        if (!ifUnfulfilledSanctions.isEmpty()) out.append(" if unfulfilled: ").append(ifUnfulfilledSanctions);
        if (!ifInactiveSanctions.isEmpty()) out.append(" if inactive: ").append(ifInactiveSanctions);
        return out.toString();
    }
}
