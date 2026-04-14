package event.eventInfo;

import jason.asSyntax.Literal;
import npl.ISanctionRule;
import npl.NPLInterpreter;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Optional;

/**
 * Captures sanction-related data shared between {@link event.normEvent.SanctionRuleApplicable}
 * and {@link event.normEvent.SanctionCreated}.
 *
 * <p>Resolves the matching sanction rule via reflection on {@code NPLInterpreter.sanctionRules},
 * matching either by consequence (when given the actual belief literal) or by trigger name
 * (when given the rule reference from the norm definition).
 */
public class SanctionInfo {

    private final String normId;
    private final String eventType;
    private final String sanction;
    private final Optional<String> sanctionRuleName;
    private final Optional<String> applicableCondition;
    private final Optional<String> consequence;
    private final transient Literal consequenceLiteral;

    public SanctionInfo(String normId, NPLInterpreter.EventType event, Literal sanction, NPLInterpreter interpreter) {
        this.normId = normId != null ? normId : "";
        this.eventType = event != null ? event.toString() : "";
        this.sanction = sanction != null ? sanction.copy().clearAnnots().toString() : "";

        // Match by consequence first, then by trigger name
        Optional<ISanctionRule> matchedRule = findMatchingRule(sanction, interpreter);
        if (matchedRule.isEmpty()) {
            matchedRule = findMatchingRuleByTrigger(sanction, interpreter);
        }
        this.sanctionRuleName = matchedRule
                .map(rule -> rule.getTrigger() != null ? rule.getTrigger().toString() : null)
                .filter(s -> s != null);
        this.applicableCondition = matchedRule
                .map(rule -> rule.getCondition() != null ? rule.getCondition().toString() : null)
                .filter(s -> s != null);
        this.consequence = matchedRule
                .map(rule -> rule.getConsequence() != null ? rule.getConsequence().toString() : null)
                .filter(s -> s != null);
        this.consequenceLiteral = matchedRule
                .map(ISanctionRule::getConsequence)
                .orElse(null);
    }

    /** Matches by consequence functor, arity, and second term. */
    @SuppressWarnings("unchecked")
    private static Optional<ISanctionRule> findMatchingRule(Literal sanction, NPLInterpreter interpreter) {
        if (sanction == null || interpreter == null) return Optional.empty();
        try {
            Field field = NPLInterpreter.class.getDeclaredField("sanctionRules");
            field.setAccessible(true);
            List<ISanctionRule> rules = (List<ISanctionRule>) field.get(interpreter);
            if (rules == null) return Optional.empty();
            return rules.stream()
                    .filter(rule -> rule.getConsequence() != null
                            && rule.getConsequence().getFunctor().equals(sanction.getFunctor())
                            && rule.getConsequence().getArity() == sanction.getArity()
                            && rule.getConsequence().getArity() >= 2
                            && rule.getConsequence().getTerm(1).toString().equals(sanction.getTerm(1).toString()))
                    .findFirst();
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    /** Matches by trigger name (rule reference). */
    @SuppressWarnings("unchecked")
    private static Optional<ISanctionRule> findMatchingRuleByTrigger(Literal sanction, NPLInterpreter interpreter) {
        if (sanction == null || interpreter == null) return Optional.empty();
        try {
            Field field = NPLInterpreter.class.getDeclaredField("sanctionRules");
            field.setAccessible(true);
            List<ISanctionRule> rules = (List<ISanctionRule>) field.get(interpreter);
            if (rules == null) return Optional.empty();
            return rules.stream()
                    .filter(rule -> rule.getTrigger() != null
                            && rule.getTrigger().toString().equals(sanction.toString()))
                    .findFirst();
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    public Optional<String> getConsequence() {
        return consequence;
    }

    public Literal getConsequenceLiteral() {
    return (consequenceLiteral);
}

    public String getNormId() {
        return normId;
    }

    public String getEventType() {
        return eventType;
    }

    public String getSanction() {
        return sanction;
    }

    public Optional<String> getSanctionRuleName() {
        return sanctionRuleName;
    }

    public Optional<String> getApplicableCondition() {
        return applicableCondition;
    }

    @Override
    public String toString() {
        StringBuilder out = new StringBuilder();
        out.append("sanction(").append(sanction).append(")");
        out.append(" norm: ").append(normId);
        out.append(" triggered on: ").append(eventType);
        sanctionRuleName.ifPresent(n -> out.append(" rule: ").append(n));
        applicableCondition.ifPresent(c -> out.append(" when: ").append(c));
        return out.toString();
    }
}
