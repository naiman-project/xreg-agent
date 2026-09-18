package log;

import adaptation.agent.ANormativeAgentSAI;
import event.normEvent.obligation.ObligationInactivated;
import event.planEvent.SelectPlanEvent;
import jason.asSemantics.*;
import jason.asSyntax.*;
import jason.pl.PlanLibraryListener;
import npl.NPLInterpreter;
import npl.NormInstance;
import npl.NormativeListener;
import sai.main.institution.ConstitutiveListener;
import sai.main.lang.semantics.statusFunction.AgentStatusFunction;
import sai.main.lang.semantics.statusFunction.EventStatusFunction;
import sai.main.lang.semantics.statusFunction.StateStatusFunction;


import java.util.List;
import java.util.Queue;

/**
 * Logs events for the {@code ca} agent which uses {@link ANormativeAgentSAI}.
 *
 */
public class AdaptiveNormativeLogAg extends ANormativeAgentSAI
        implements GoalListener, CircumstanceListener, PlanLibraryListener, NormativeListener, ConstitutiveListener {

    private AgentLoggingHelper helper;

   
    public AdaptiveNormativeLogAg() {
        super();
        // helper is created in initAg() when the agent name is available
    }

    @Override
public void initAg() {
    super.initAg();

    this.helper = new AgentLoggingHelper(ts.getAgArch().getAgName());

    getTS().addGoalListener(this);
    getPL().addListener(this);

    try {
        this.interpreter.addListener(this);
        this.saiEngine.addConstitutiveListener(this);
    } catch (Exception e) {
        System.err.println("[AdaptiveNormativeLogAg] Warning: could not register NormativeListener: " + e.getMessage());
    }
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

    super.eventAdded(e);
    if (helper != null) {
        helper.onEventAdded(e, getBB());
    }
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

    @Override
    public void addStateAssignment(String assignee, StateStatusFunction sf) {
        helper.onStateAssignmentAdded(assignee, sf);
    }

    @Override
    public void addAgentAssignment(String assignee, AgentStatusFunction sf) {
        helper.onAgentAssignmentAdded(assignee, sf);
    }

    @Override
    public void addEventAssignment(String assignee, EventStatusFunction sf, Atom agent) {
        helper.onEventAssignmentAdded(assignee, sf, agent);
    }

    @Override
    public void removeStateAssignment(String assignee, StateStatusFunction sf) {
        helper.onStateAssignmentRemoved(assignee, sf);
    }

    @Override
    public void removeAgentAssignment(String assignee, AgentStatusFunction sf) {
        helper.onAgentAssignmentRemoved(assignee, sf);
    }

    @Override
    public void removeEventAssignment(String assignee, EventStatusFunction sf, AgentStatusFunction agent) {
        helper.onEventAssignmentRemoved(assignee, sf, agent);
    }
}
