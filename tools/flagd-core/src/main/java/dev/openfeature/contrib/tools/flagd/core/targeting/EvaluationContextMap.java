package dev.openfeature.contrib.tools.flagd.core.targeting;

import dev.openfeature.sdk.EvaluationContext;
import java.util.AbstractMap;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * A read-only, lazily converted view of an {@link EvaluationContext} for JSON Logic evaluation.
 *
 * <p>JSON Logic rules normally read only a small subset of an evaluation context. Converting the
 * complete context with {@link EvaluationContext#asObjectMap()} recursively copies every map and
 * list on every flag evaluation. This view converts only values the rule actually reads while
 * retaining the synthetic flagd properties and their precedence over user-provided attributes.
 */
final class EvaluationContextMap extends StructureMap {

    private final String targetingKey;
    private final String flagKey;
    private final long timestamp;

    EvaluationContextMap(EvaluationContext context, String flagKey, long timestamp) {
        super(context);
        this.targetingKey = context.getTargetingKey();
        this.flagKey = flagKey;
        this.timestamp = timestamp;
    }

    @Override
    public boolean containsKey(Object key) {
        return Operator.TARGET_KEY.equals(key) || Operator.FLAGD_PROPS_KEY.equals(key) || super.containsKey(key);
    }

    @Override
    public Object get(Object key) {
        if (Operator.TARGET_KEY.equals(key)) {
            return targetingKey;
        }
        if (Operator.FLAGD_PROPS_KEY.equals(key)) {
            return new FlagdPropertiesMap(flagKey, timestamp);
        }
        return super.get(key);
    }

    @Override
    public int size() {
        int size = super.size();
        if (!super.containsKey(Operator.TARGET_KEY)) {
            size++;
        }
        if (!super.containsKey(Operator.FLAGD_PROPS_KEY)) {
            size++;
        }
        return size;
    }

    @Override
    public Set<Entry<String, Object>> entrySet() {
        Set<Entry<String, Object>> entries = new LinkedHashSet<>();
        for (Entry<String, Object> entry : super.entrySet()) {
            if (!Operator.TARGET_KEY.equals(entry.getKey()) && !Operator.FLAGD_PROPS_KEY.equals(entry.getKey())) {
                entries.add(entry);
            }
        }
        entries.add(new SimpleImmutableEntry<>(Operator.TARGET_KEY, targetingKey));
        entries.add(new SimpleImmutableEntry<>(Operator.FLAGD_PROPS_KEY, new FlagdPropertiesMap(flagKey, timestamp)));
        return Collections.unmodifiableSet(entries);
    }

    private static final class FlagdPropertiesMap extends AbstractMap<String, Object> {

        private final String flagKey;
        private final long timestamp;

        private FlagdPropertiesMap(String flagKey, long timestamp) {
            this.flagKey = flagKey;
            this.timestamp = timestamp;
        }

        @Override
        public boolean containsKey(Object key) {
            return Operator.FLAG_KEY.equals(key) || Operator.TIME_STAMP.equals(key);
        }

        @Override
        public Object get(Object key) {
            if (Operator.FLAG_KEY.equals(key)) {
                return flagKey;
            }
            if (Operator.TIME_STAMP.equals(key)) {
                return timestamp;
            }
            return null;
        }

        @Override
        public int size() {
            return 2;
        }

        @Override
        public Set<Entry<String, Object>> entrySet() {
            Set<Entry<String, Object>> entries = new LinkedHashSet<>();
            entries.add(new SimpleImmutableEntry<>(Operator.FLAG_KEY, flagKey));
            entries.add(new SimpleImmutableEntry<>(Operator.TIME_STAMP, timestamp));
            return Collections.unmodifiableSet(entries);
        }
    }
}
