package log;

import event.planEvent.SelectPlanEvent;
import jason.asSemantics.*;
import jason.asSyntax.Literal;
import jason.asSyntax.Plan;
import jason.asSyntax.Term;
import jason.asSyntax.Trigger;
import jason.pl.PlanLibraryListener;
import npl.NPLInterpreter;
import npl.NormInstance;
import npl.NormativeAg;
import npl.NormativeListener;
import util.NPLMonitor;

import java.util.List;
import java.util.Queue;

/**
 * Logs events for agents that extend {@link NormativeAg}.
 *
 * <p>All logging logic is delegated to {@link AgentLoggingHelper}.
 * This class only implements the listener interfaces and forwards calls.</p>
 */
public class NormativeLogAg extends NormativeAg
        implements GoalListener, CircumstanceListener, PlanLibraryListener, NormativeListener {

    private AgentLoggingHelper helper;

    public NormativeLogAg() {
        // helper is created in initAg() when the agent name is available
    }

    @Override
    public void initAg() {
        super.initAg();

        // Create the shared logging helper
        this.helper = new AgentLoggingHelper(ts.getAgArch().getAgName());

        // NPL Monitor GUI (for debugging norms)
        NPLMonitor gui = new NPLMonitor();
        try {
            gui.add(getTS().getAgArch().getAgName(), interpreter);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        // Register all listeners
        getTS().addGoalListener(this);
        getTS().getC().addEventListener(this);
        getPL().addListener(this);
        this.interpreter.addListener(this);
    }

    // ── Agent overrides ───────────────────────────────────────────────

    @Override
    public Option selectOption(List<Option> options) throws NoOptionException {
        final SelectPlanEvent event = new SelectPlanEvent(getTS().getC().getSelectedEvent().getTrigger(), options);
        final Option selected = super.selectOption(options);
        event.setSelected(selected);
        helper.onPlanOptionSelected(event);
        return selected;
    }

    @Override
    public Message selectMessage(Queue<Message> messages) {
        Message message = super.selectMessage(messages);
        helper.onMessageSelected(message);
        return message;
    }

    @Override
    public boolean socAcc(Message m) {
        boolean accept = super.socAcc(m);
        if (accept) {
            helper.onMessageAccepted(m);
        }
        return accept;
    }

    // ── GoalListener ──────────────────────────────────────────────────

    @Override
    public void goalStarted(Event goal) {
        helper.onGoalStarted(goal);
    }

    @Override
    public void goalFinished(Trigger goal, GoalStates result) {
        helper.onGoalFinished(goal, result, getTS().getC().getSelectedIntention());
    }

    @Override
    public void goalFailed(Trigger goal, Term reason) {
        helper.onGoalFailed(goal, getTS().getC().getSelectedIntention());
    }

    @Override
    public void goalSuspended(Trigger goal, Term reason) {
        helper.onGoalSuspended(goal, getTS().getC().getSelectedIntention(), reason);
    }

    @Override
    public void goalResumed(Trigger goal, Term reason) {
        helper.onGoalResumed(goal, getTS().getC().getSelectedIntention(), reason);
    }

    @Override
    public void goalExecuting(Trigger goal, Term reason) {
        helper.onGoalExecuting(goal, getTS().getC().getSelectedIntention(), reason);
    }

    // ── CircumstanceListener ──────────────────────────────────────────

    @Override
    public void eventAdded(Event e) {
        helper.onEventAdded(e, getBB());
    }

    @Override
    public void intentionAdded(Intention i) {
        helper.onIntentionAdded(i);
    }

    @Override
    public void intentionDropped(Intention i) {
        helper.onIntentionDropped(i);
    }

    @Override
    public void intentionSuspended(Trigger t, Intention i, Term reason) {
        helper.onIntentionSuspended(i, reason);
    }

    @Override
    public void intentionWaiting(Intention i, Term reason) {
        helper.onIntentionWaiting(i, reason);
    }

    // ── PlanLibraryListener ───────────────────────────────────────────

    @Override
    public void planAdded(Plan plan) {
        helper.onPlanAdded(plan);
    }

    @Override
    public void planRemoved(Plan plan) {
        helper.onPlanRemoved(plan);
    }

    // ── NormativeListener ─────────────────────────────────────────────

    @Override
    public void created(NormInstance o) {
        helper.onNormCreated(o);
    }

    @Override
    public void fulfilled(NormInstance o) {
        helper.onNormFulfilled(o, interpreter, getBB());
    }

    @Override
    public void unfulfilled(NormInstance o) {
        helper.onNormUnfulfilled(o, interpreter, getBB());
    }

    @Override
    public void inactive(NormInstance o) {
        helper.onNormInactive(o, interpreter, getBB());
    }

    @Override
    public void sanction(String normId, NPLInterpreter.EventType event, Literal sanction) {
        // no-op: sanction events handled via logSanctionRules in the helper
    }
}
