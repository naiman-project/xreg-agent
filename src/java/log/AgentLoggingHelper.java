package log;
import event.beliefEvent.BeliefAdded;
import event.beliefEvent.BeliefFromSrcAdded;
import event.beliefEvent.BeliefFromSrcRemoved;
import event.beliefEvent.BeliefRemoved;
import event.goalEvent.GoalCreated;
import event.goalEvent.GoalRemoved;
import event.goalEvent.GoalResumed;
import event.goalEvent.GoalSuspended;
import event.goalEvent.PlanSelected;
import event.intentionEvent.IntentionCreated;
import event.intentionEvent.IntentionRemoved;
import event.intentionEvent.IntentionSuspended;
import event.intentionEvent.IntentionWaiting;
import event.eventInfo.SanctionInfo;
import event.normEvent.SanctionCreated;
import event.normEvent.SanctionRuleApplicable;
import event.normEvent.constitutive.*;
import event.normEvent.obligation.ObligationActivated;
import event.normEvent.obligation.ObligationFulfilled;
import event.normEvent.obligation.ObligationInactivated;
import event.normEvent.obligation.ObligationUnfulfilled;
import event.normEvent.permission.PermissionActivated;
import event.normEvent.permission.PermissionInactivated;
import event.normEvent.prohibition.ProhibitionActivated;
import event.normEvent.prohibition.ProhibitionFulfilled;
import event.normEvent.prohibition.ProhibitionInactivated;
import event.normEvent.prohibition.ProhibitionUnfulfilled;
import event.perceptEvent.NewPercept;
import event.planEvent.PlanAdded;
import event.planEvent.PlanRemoved;
import event.planEvent.SelectPlanEvent;
import event.signalEvent.NewAgentSignal;
import event.signalEvent.NewArtifactSignal;
import event.speechActMessageEvent.NewSpeechActMessage;
import event.speechActMessageEvent.SelectedMessage;
import jason.asSemantics.Event;
import jason.asSemantics.GoalListener.GoalStates;
import jason.asSemantics.Intention;
import jason.asSemantics.Message;
import jason.asSyntax.*;
import jason.bb.BeliefBase;
import logger.EventLogger;
import logger.EventLoggerImpl;
import npl.NPLInterpreter;
import npl.NormInstance;
import sai.main.lang.semantics.statusFunction.AgentStatusFunction;
import sai.main.lang.semantics.statusFunction.EventStatusFunction;
import sai.main.lang.semantics.statusFunction.StateStatusFunction;

import java.util.List;

/**
 * This is a helper class that have Shared logging logic used by both {@link NormativeLogAg} and {@link AdaptiveNormativeLogAg}.
 */
public class AgentLoggingHelper {

    private final EventLogger eventLogger;
    private final String agentName;

    /**
     * Creates a helper for the given agent.
     * @param agentName the name of the agent whose events are logged
     */
    public AgentLoggingHelper(String agentName) {
        this.agentName = agentName;
        this.eventLogger = EventLoggerImpl.getLogger();
    }

    // ── Goal events ──────────────────────────────────────────────────

    public void onGoalStarted(Event goal) {
        eventLogger.publishEvent(agentName, new GoalCreated(goal));
    }

    public void onGoalFinished(Trigger goal, GoalStates result, Intention selectedIntention) {
        eventLogger.publishEvent(agentName, new GoalRemoved(goal, result, selectedIntention));
    }

    public void onGoalFailed(Trigger goal, Intention selectedIntention) {
        eventLogger.publishEvent(agentName, new GoalRemoved(goal, GoalStates.failed, selectedIntention));
    }

    public void onGoalSuspended(Trigger goal, Intention selectedIntention, Term reason) {
        eventLogger.publishEvent(agentName, new GoalSuspended(goal, selectedIntention, reason));
    }

    public void onGoalResumed(Trigger goal, Intention selectedIntention, Term reason) {
        eventLogger.publishEvent(agentName, new GoalResumed(goal, selectedIntention, reason));
    }

    public void onGoalExecuting(Trigger goal, Intention selectedIntention, Term reason) {
        eventLogger.publishEvent(agentName, new PlanSelected(goal, selectedIntention, reason));
    }

    // ── Belief / Signal events ────────────────────────────────────────

    public void onEventAdded(Event e, BeliefBase bb) {
        Trigger trigger = e.getTrigger();
        if (trigger.getType().equals(Trigger.TEType.belief)) {
            Literal beliefBaseLiteral = bb.contains(trigger.getLiteral());

            switch (trigger.getOperator()) {
                case add -> {
                    Literal src = trigger.getLiteral().getAnnot("source");
                    if (src != null && src.getTerms().stream().anyMatch(s -> s.toString().equals("percept"))) {
                        eventLogger.publishEvent(agentName, new NewPercept(trigger));
                    }
                    if (beliefBaseLiteral == null) {
                        eventLogger.publishEvent(agentName, new NewArtifactSignal(trigger));
                    } else if (beliefBaseLiteral.getSources().size() == 1) {
                        eventLogger.publishEvent(agentName, new BeliefAdded(trigger));
                    } else {
                        eventLogger.publishEvent(agentName, new BeliefFromSrcAdded(trigger));
                    }
                }
                case del -> {
                    eventLogger.publishEvent(agentName, new BeliefFromSrcRemoved(trigger));
                    if (beliefBaseLiteral == null) {
                        eventLogger.publishEvent(agentName, new BeliefRemoved(trigger));
                    }
                }
            }
        } else if (trigger.getType().equals(Trigger.TEType.signal)) {
            eventLogger.publishEvent(agentName, new NewAgentSignal(trigger));
        }
    }

    // ── Intention events ──────────────────────────────────────────────

    public void onIntentionAdded(Intention i) {
        eventLogger.publishEvent(agentName, new IntentionCreated(i));
    }

    public void onIntentionDropped(Intention i) {
        eventLogger.publishEvent(agentName, new IntentionRemoved(i));
    }

    public void onIntentionSuspended(Intention i, Term reason) {
        eventLogger.publishEvent(agentName, new IntentionSuspended(i, reason));
    }

    public void onIntentionWaiting(Intention i, Term reason) {
        eventLogger.publishEvent(agentName, new IntentionWaiting(i, reason));
    }

    // ── Message events ────────────────────────────────────────────────

    public void onMessageSelected(Message message) {
        eventLogger.publishEvent(agentName, new SelectedMessage(message));
    }

    public void onMessageAccepted(Message m) {
        eventLogger.publishEvent(agentName, new NewSpeechActMessage(m));
    }

    public void onPlanOptionSelected(SelectPlanEvent event) {
        eventLogger.publishEvent(agentName, event);
    }

    // ── Plan events ───────────────────────────────────────────────────

    public void onPlanAdded(Plan plan) {
        eventLogger.publishEvent(agentName, new PlanAdded(plan));
    }

    public void onPlanRemoved(Plan plan) {
        eventLogger.publishEvent(agentName, new PlanRemoved(plan));
    }

    // ── Norm events ───────────────────────────────────────────────────

    public void onNormCreated(NormInstance o) {
        if (o.isObligation()) {
            eventLogger.publishEvent(agentName, new ObligationActivated(o));
        } else if (o.isProhibition()) {
            eventLogger.publishEvent(agentName, new ProhibitionActivated(o));
        } else if (o.isPermission()) {
            eventLogger.publishEvent(agentName, new PermissionActivated(o));
        }
    }

    public void onNormFulfilled(NormInstance o, NPLInterpreter interpreter, BeliefBase bb) {
        if (o.isObligation()) {
            eventLogger.publishEvent(agentName, new ObligationFulfilled(o));
        } else if (o.isProhibition()) {
            eventLogger.publishEvent(agentName, new ProhibitionFulfilled(o));
        }
        logSanctionRules(o, NPLInterpreter.EventType.fulfilled, interpreter, bb);
    }

    public void onNormUnfulfilled(NormInstance o, NPLInterpreter interpreter, BeliefBase bb) {
        if (o.isObligation()) {
            eventLogger.publishEvent(agentName, new ObligationUnfulfilled(o));
        } else if (o.isProhibition()) {
            eventLogger.publishEvent(agentName, new ProhibitionUnfulfilled(o));
        }
        logSanctionRules(o, NPLInterpreter.EventType.unfulfilled, interpreter, bb);
    }

    public void onNormInactive(NormInstance o, NPLInterpreter interpreter, BeliefBase bb) {
        if (o.isObligation()) {
            eventLogger.publishEvent(agentName, new ObligationInactivated(o));
        } else if (o.isProhibition()) {
            eventLogger.publishEvent(agentName, new ProhibitionInactivated(o));
        } else if (o.isPermission()) {
            eventLogger.publishEvent(agentName, new PermissionInactivated(o));
        }
        logSanctionRules(o, NPLInterpreter.EventType.inactive, interpreter, bb);
    }

    // ── Private sanction helper ───────────────────────────────────────

    /**
     * For each sanction rule reference on the norm, logs SanctionRuleApplicable
     * and SanctionCreated (if the consequence belief already exists in the BB).
     *
     * @param o           the norm instance
     * @param eventType   fulfilled / unfulfilled / inactive
     * @param interpreter the NPL interpreter (needed to resolve sanction rules)
     * @param bb          the agent's belief base (needed to check consequence belief)
     */
    private void logSanctionRules(NormInstance o, NPLInterpreter.EventType eventType,
                                  NPLInterpreter interpreter, BeliefBase bb) {
        try {
            List<Literal> sanctionRefs = switch (eventType) {
                case unfulfilled -> o.getNorm().ifUnfulfilledSanction();
                case fulfilled   -> o.getNorm().ifFulfilledSanction();
                case inactive    -> o.getNorm().ifInactiveSanction();
                default          -> null;
            };
            if (sanctionRefs == null) return;

            for (Literal sr : sanctionRefs) {
                SanctionInfo info = new SanctionInfo(o.getNorm().getId(), eventType, sr, interpreter);
                eventLogger.publishEvent(agentName, new SanctionRuleApplicable(info));

                Literal consequence = info.getConsequenceLiteral();
                if (consequence != null && bb.contains(consequence) != null) {
                    eventLogger.publishEvent(agentName, new SanctionCreated(info));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void onStateAssignmentAdded(String assignee, StateStatusFunction sf) {
        eventLogger.publishEvent(agentName, new StateStatusFunctionAdded(assignee, sf));
    }

    public void onAgentAssignmentAdded(String assignee, AgentStatusFunction sf) {
        eventLogger.publishEvent(agentName, new AgentStatusFunctionAdded(assignee, sf));
    }

    public void onEventAssignmentAdded(String assignee, EventStatusFunction sf, Atom agent) {
        eventLogger.publishEvent(agentName, new EventStatusFunctionAdded(assignee, sf, agent));
    }

    public void onStateAssignmentRemoved(String assignee, StateStatusFunction sf) {
        eventLogger.publishEvent(agentName, new StateStatusFunctionSuppressed(assignee, sf));
    }

    public void onAgentAssignmentRemoved(String assignee, AgentStatusFunction sf) {
        eventLogger.publishEvent(agentName, new AgentStatusFunctionSuppressed(assignee, sf));
    }

    public void onEventAssignmentRemoved(String assignee, EventStatusFunction sf, AgentStatusFunction agent) {
        eventLogger.publishEvent(agentName, new EventStatusFunctionSuppressed(assignee, sf, agent));
    }
}
