package log;

import event.beliefEvent.BeliefAdded;
import event.beliefEvent.BeliefFromSrcAdded;
import event.beliefEvent.BeliefFromSrcRemoved;
import event.beliefEvent.BeliefRemoved;
import event.goalEvent.GoalCreated;
import event.goalEvent.GoalRemoved;
import event.goalEvent.GoalSuspended;
import event.goalEvent.GoalResumed;
import event.goalEvent.PlanSelected;
import event.intentionEvent.*;
import event.eventInfo.SanctionInfo;
import event.normEvent.SanctionCreated;
import event.normEvent.SanctionRuleApplicable;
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
import jason.asSemantics.*;
import jason.asSyntax.Literal;
import jason.asSyntax.Plan;
import jason.asSyntax.Term;
import jason.asSyntax.Trigger;
import jason.pl.PlanLibraryListener;
import logger.EventLogger;
import logger.EventLoggerImpl;
import npl.NPLInterpreter;
import npl.NormInstance;
import npl.NormativeAg;
import npl.NormativeListener;
import util.NPLMonitor;

import java.util.List;
import java.util.Queue;


/**
 * This class logs events related to goals, circumstance, and plan library.
 */
public class NormativeLogAg extends NormativeAg implements GoalListener, CircumstanceListener, PlanLibraryListener, NormativeListener {

    private final EventLogger eventLogger;
    private String agentName;
   

    /**
     * Creates a new instance of {@link NormativeLogAg} without a norms file.
     */
    public NormativeLogAg() {
        eventLogger = EventLoggerImpl.getLogger();
    }

    // from Agent class

    @Override
    public void initAg() {
        super.initAg();
        NPLMonitor gui = new NPLMonitor();
        try {
            gui.add(getTS().getAgArch().getAgName(), interpreter);

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        this.agentName = ts.getAgArch().getAgName();
    

        // add listeners
        getTS().addGoalListener(this);
        getTS().getC().addEventListener(this);
        getPL().addListener(this);
        this.interpreter.addListener(this);
    }

    @Override
    public Option selectOption(List<Option> options) throws NoOptionException {
        final SelectPlanEvent event = new SelectPlanEvent(getTS().getC().getSelectedEvent().getTrigger(), options);
        final Option selected = super.selectOption(options);
        event.setSelected(selected);
        eventLogger.publishEvent(agentName, event);
        return selected;
    }

    // Goal  Listener Interface 

    @Override
    public void goalStarted(Event goal) {
        this.eventLogger.publishEvent(agentName, new GoalCreated(goal));
       
    }

    @Override
    public void goalFinished(Trigger goal, GoalStates result) {
        this.eventLogger.publishEvent(agentName, new GoalRemoved(goal, result, getTS().getC().getSelectedIntention()));
    }

    @Override
    public void goalFailed(Trigger goal, Term reason) {
        this.eventLogger.publishEvent(agentName, new GoalRemoved(goal, GoalStates.failed, getTS().getC().getSelectedIntention()));
    }

    @Override
    public void goalSuspended(Trigger goal, Term reason) {
        this.eventLogger.publishEvent(agentName, new GoalSuspended(goal, getTS().getC().getSelectedIntention(), reason));
    }
   @Override
    public void goalResumed(Trigger goal, Term reason) {
        this.eventLogger.publishEvent(agentName, new GoalResumed(goal, getTS().getC().getSelectedIntention(), reason));
    }
    @Override
    public void goalExecuting(Trigger goal, Term reason) {
        this.eventLogger.publishEvent(agentName, new PlanSelected(goal, getTS().getC().getSelectedIntention(), reason));
    }

    // Circumstance Listener Interface

    @Override
    public void eventAdded(Event e) {
        Trigger trigger = e.getTrigger();
        if (trigger.getType().equals(Trigger.TEType.belief)) {
            Literal beliefBaseLiteral = getBB().contains(trigger.getLiteral());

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
        } else if (trigger.getType().equals(Trigger.TEType.signal)) { // signal message from another agent
            eventLogger.publishEvent(agentName, new NewAgentSignal(trigger));
        }
    }
    
    @Override
    public void intentionAdded(Intention i) {
        this.eventLogger.publishEvent(agentName, new IntentionCreated(i));
    }

    @Override
    public void intentionDropped(Intention i) {
        this.eventLogger.publishEvent(agentName, new IntentionRemoved(i));
    }

    @Override
    public void intentionSuspended(Trigger t, Intention i, Term reason) {
        this.eventLogger.publishEvent(agentName, new IntentionSuspended(i, reason));
    }

    @Override
    public void intentionWaiting(Intention i, Term reason) {
        System.out.println(reason);
        this.eventLogger.publishEvent(agentName, new IntentionWaiting(i, reason));
    }

    // Agent class

    @Override
    public Message selectMessage(Queue<Message> messages) {
        Message message = super.selectMessage(messages);
        this.eventLogger.publishEvent(agentName, new SelectedMessage(message));
        return message;
    }

    @Override
    public boolean socAcc(Message m) {
        boolean accept = super.socAcc(m);
        if (accept) {
            this.eventLogger.publishEvent(agentName, new NewSpeechActMessage(m));
        }
        return accept;
    }

    // Plan listener Interface

    @Override
    public void planAdded(Plan plan) {
        this.eventLogger.publishEvent(agentName, new PlanAdded(plan));
    }

    @Override
    public void planRemoved(Plan plan) {
        this.eventLogger.publishEvent(agentName, new PlanRemoved(plan));
    }
    // Normative Listener Interface

    @Override
    public void created(NormInstance o) {
        if (o.isObligation()) {
            eventLogger.publishEvent(agentName, new ObligationActivated(o));
        } else if (o.isProhibition()) {
            eventLogger.publishEvent(agentName, new ProhibitionActivated(o));
        } else if (o.isPermission()) {
            eventLogger.publishEvent(agentName, new PermissionActivated(o));
        }
    }

    @Override
    public void fulfilled(NormInstance o) {
        if (o.isObligation()) {
            eventLogger.publishEvent(agentName, new ObligationFulfilled(o));
        } else if (o.isProhibition()) {
            eventLogger.publishEvent(agentName, new ProhibitionFulfilled(o));
        }
        logSanctionRules(o, NPLInterpreter.EventType.fulfilled);
    }

    @Override
    public void unfulfilled(NormInstance o) {
        if (o.isObligation()) {
            eventLogger.publishEvent(agentName, new ObligationUnfulfilled(o));
        } else if (o.isProhibition()) {
            eventLogger.publishEvent(agentName, new ProhibitionUnfulfilled(o));
        }
        logSanctionRules(o, NPLInterpreter.EventType.unfulfilled);
    }

    @Override
    public void inactive(NormInstance o) {
        if (o.isObligation()) {
            eventLogger.publishEvent(agentName, new ObligationInactivated(o));
        } else if (o.isProhibition()) {
            eventLogger.publishEvent(agentName, new ProhibitionInactivated(o));
        } else if (o.isPermission()) {
            eventLogger.publishEvent(agentName, new PermissionInactivated(o));
        }
        logSanctionRules(o, NPLInterpreter.EventType.inactive);
    }

    /**
     * For each sanction rule reference on the norm, logs SanctionRuleApplicable.
     * Then checks if NPL added the sanction belief to BB if yes, logs SanctionCreated.
     */
    private void logSanctionRules(NormInstance o, NPLInterpreter.EventType eventType) {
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
                if (consequence != null && getBB().contains(consequence) != null) {
                    eventLogger.publishEvent(agentName, new SanctionCreated(info));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void sanction(String normId, NPLInterpreter.EventType event, Literal sanction) {
    }
}
