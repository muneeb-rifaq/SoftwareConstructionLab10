package graph;

import java.util.*;

/**
 * An implementation of Graph using a list of Vertex objects that store
 * outgoing edges. Vertex is a mutable helper class.
 *
 * Rep:
 * - vertices: list of Vertex objects representing the graph's vertices.
 *
 * Abstraction function:
 *   AF(vertices) = directed graph G where the vertex label set is the
 *     set of labels of Vertex objects in the list, and for each Vertex v
 *     and each mapping (t -> w) in v.targets, there is an edge from
 *     v.label to t with weight w.
 *
 * Representation invariant:
 *   - vertices != null
 *   - there are no null Vertex elements in the list
 *   - each Vertex satisfies its checkRep()
 *   - all vertex labels are non-null and unique (no duplicate labels)
 *   - all Vertex.targets map to non-null labels and positive weights
 *
 * Safety from rep exposure:
 *   - vertices list is private and never returned
 *   - methods return defensive copies (vertices(), sources(), targets())
 *   - Vertex's internal maps are never returned directly
 */
public class ConcreteVerticesGraph implements Graph<String> {

    private final List<Vertex> vertices = new ArrayList<>();

    public ConcreteVerticesGraph() {
        checkRep();
    }

    private void checkRep() {
        assert vertices != null : "vertices null";
        Set<String> labels = new HashSet<>();
        for (Vertex v : vertices) {
            assert v != null : "null vertex in list";
            v.checkRep();
            assert v.getLabel() != null : "vertex label null";
            assert !labels.contains(v.getLabel()) : "duplicate vertex label " + v.getLabel();
            labels.add(v.getLabel());
        }
    }

    private Vertex findVertex(String label) {
        for (Vertex v : vertices) {
            if (v.getLabel().equals(label)) {
                return v;
            }
        }
        return null;
    }

    @Override
    public boolean add(String vertex) {
        if (vertex == null) {
            throw new NullPointerException("vertex is null");
        }
        if (findVertex(vertex) != null) {
            return false;
        }
        vertices.add(new Vertex(vertex));
        checkRep();
        return true;
    }

    @Override
    public int set(String source, String target, int weight) {
        if (source == null || target == null) {
            throw new NullPointerException("source or target is null");
        }
        if (weight < 0) {
            throw new IllegalArgumentException("weight must be nonnegative");
        }

        // ensure source and target vertices exist when weight > 0
        Vertex s = findVertex(source);
        if (s == null && weight > 0) {
            s = new Vertex(source);
            vertices.add(s);
        }
        Vertex t = findVertex(target);
        if (t == null && weight > 0) {
            t = new Vertex(target);
            vertices.add(t);
        }

        // if source doesn't exist and weight==0, nothing to remove
        if (s == null) {
            checkRep();
            return 0;
        }

        Integer prev = s.getTargetWeight(target);
        if (weight == 0) {
            if (prev != null) {
                s.removeTarget(target);
                checkRep();
                return prev;
            } else {
                checkRep();
                return 0;
            }
        } else {
            // add or update
            if (prev != null) {
                s.setTarget(target, weight);
                checkRep();
                return prev;
            } else {
                s.setTarget(target, weight);
                checkRep();
                return 0;
            }
        }
    }

    @Override
    public boolean remove(String vertex) {
        if (vertex == null) {
            throw new NullPointerException("vertex is null");
        }
        Vertex v = findVertex(vertex);
        if (v == null) {
            checkRep();
            return false;
        }
        // remove vertex object
        vertices.remove(v);
        // remove any edges in other vertices targeting this vertex
        for (Vertex other : vertices) {
            other.removeTarget(vertex);
        }
        checkRep();
        return true;
    }

    @Override
    public Set<String> vertices() {
        Set<String> result = new HashSet<>();
        for (Vertex v : vertices) {
            result.add(v.getLabel());
        }
        return result;
    }

    @Override
    public Map<String, Integer> sources(String target) {
        if (target == null) {
            throw new NullPointerException("target is null");
        }
        Map<String, Integer> result = new HashMap<>();
        for (Vertex v : vertices) {
            Integer w = v.getTargetWeight(target);
            if (w != null) {
                result.put(v.getLabel(), w);
            }
        }
        return result;
    }

    @Override
    public Map<String, Integer> targets(String source) {
        if (source == null) {
            throw new NullPointerException("source is null");
        }
        Vertex s = findVertex(source);
        if (s == null) {
            return new HashMap<>();
        }
        // defensive copy
        return s.targetsCopy();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Vertices: ");
        sb.append(vertices());
        sb.append("; Edges: ");
        List<String> parts = new ArrayList<>();
        for (Vertex v : vertices) {
            Map<String, Integer> outs = v.targetsCopy();
            for (Map.Entry<String, Integer> e : outs.entrySet()) {
                parts.add(v.getLabel() + "->" + e.getKey() + ":" + e.getValue());
            }
        }
        sb.append(String.join(", ", parts));
        return sb.toString();
    }

    /**
     * Mutable Vertex helper contained in ConcreteVerticesGraph.
     *
     * AF:
     *   AF(label, targets) = vertex with label `label` and outgoing edges described
     *   by `targets`.
     *
     * RI:
     *   - label != null
     *   - targets != null
     *   - no null keys in targets
     *   - no non-positive weights in targets
     *
     * Safety from rep exposure:
     *   - fields private
     *   - targetsCopy returns a defensive copy
     */
    public static class Vertex {
        private final String label;
        private final Map<String, Integer> targets = new HashMap<>();

        public Vertex(String label) {
            if (label == null) {
                throw new NullPointerException("label null");
            }
            this.label = label;
            checkRep();
        }

        private void checkRep() {
            assert label != null;
            assert targets != null;
            for (Map.Entry<String, Integer> e : targets.entrySet()) {
                assert e.getKey() != null;
                assert e.getValue() != null;
                assert e.getValue() > 0;
            }
        }

        public String getLabel() {
            return label;
        }

        public Integer getTargetWeight(String to) {
            return targets.get(to);
        }

        public void setTarget(String to, int weight) {
            if (to == null) {
                throw new NullPointerException("target null");
            }
            if (weight <= 0) {
                throw new IllegalArgumentException("weight must be > 0");
            }
            targets.put(to, weight);
            checkRep();
        }

        public void removeTarget(String to) {
            targets.remove(to);
            checkRep();
        }

        public Map<String, Integer> targetsCopy() {
            return new HashMap<>(targets);
        }

        @Override
        public String toString() {
            return label + "->" + targets.toString();
        }
    }

}
