package dev.openfeature.contrib.tools.flagd.core.targeting;

import dev.openfeature.sdk.Structure;
import dev.openfeature.sdk.Value;
import java.util.AbstractList;
import java.util.AbstractMap;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * A read-only, lazily converted view of an OpenFeature {@link Structure}.
 */
class StructureMap extends AbstractMap<String, Object> {

    private final Structure structure;

    StructureMap(Structure structure) {
        this.structure = structure;
    }

    @Override
    public boolean containsKey(Object key) {
        return key instanceof String && structure.getValue((String) key) != null;
    }

    @Override
    public Object get(Object key) {
        if (!(key instanceof String)) {
            return null;
        }
        return convertValue(structure.getValue((String) key));
    }

    @Override
    public int size() {
        return structure.keySet().size();
    }

    @Override
    public Set<Entry<String, Object>> entrySet() {
        Set<Entry<String, Object>> entries = new LinkedHashSet<>();
        for (String key : structure.keySet()) {
            entries.add(new SimpleImmutableEntry<>(key, get(key)));
        }
        return Collections.unmodifiableSet(entries);
    }

    private static Object convertValue(Value value) {
        if (value == null || value.isNull()) {
            return null;
        }
        if (value.isStructure()) {
            return new StructureMap(value.asStructure());
        }
        if (value.isList()) {
            return new ValueList(value.asList());
        }
        return value.asObject();
    }

    private static final class ValueList extends AbstractList<Object> {

        private final List<Value> values;

        private ValueList(List<Value> values) {
            this.values = values;
        }

        @Override
        public Object get(int index) {
            return convertValue(values.get(index));
        }

        @Override
        public int size() {
            return values.size();
        }
    }
}
