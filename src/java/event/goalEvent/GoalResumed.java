package event.goalEvent;

import jason.asSemantics.GoalListener.GoalStates;
import jason.asSemantics.Intention;
import jason.asSyntax.Term;
import jason.asSyntax.Trigger;

/**
 * A specific goal event that represents a resumed goal event.
 * Fired when a previously suspended goal resumes execution.
 */
public class GoalResumed extends GoalEvent {

    /**
     * Creates an instance of {@link GoalResumed}.
     * @param goal the trigger of the goal
     * @param intention the intention that was resumed
     * @param reason the reason the goal was resumed
     */
    public GoalResumed(Trigger goal, Intention intention, Term reason) {
        super(goal, GoalStates.resumed, intention, reason);
    }

    @Override
    public String logEvent() {
        return "Goal " + this.getGoalInfo().getGoalFunctor() + " resumed"
                + this.getReasonInfo().map(r -> " reason: " + r).orElse("");
    }
}
