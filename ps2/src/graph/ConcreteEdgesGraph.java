package graph;

import java.util.*;

/**
 * An implementation of Graph using an explicit edge list and a vertex set.
 * 
 * Rep:
 *   - vertices: set of vertex labels present in the graph.
 *   - edges: list of Edge objects representing directed weighted edges.
 * 
 * Abstraction function:
 *   AF(vertices, edges) = directed weighted graph G where
 *     - the set of vertex labels in G is exactly `vertices`, and
 *     - for each edge e in `edges`, there is an edge from e.getSource()
 *       to e.getTarget() with weight e.getWeight().
 * 
 * Representation invariant:
 *   - vertices != null
 *   - edges != null
 *   - no null label in vertices
 *   - every Edge in edges is non-null and satisfies its checkRep()
 *   - each Edge's source and target must be elements of vertices
 *   - each Edge weight > 0
 *   - there is at most one edge in edges with the same (source, target) pair
 * 
 * Safety from rep exposure:
 *   - all mutable fields are private and final
 *   - methods return defensive copies (vertices(), sources(), targets())
 *   - Edge is immutable (all fields final) and not exposed directly
 */
public class ConcreteEdgesGraph implements Graph<String> {

    private final Set<String> vertices = new HashSet<>();
    private final List<Edge> edges = new ArrayList<>();

    // constructor
    public ConcreteEdgesGraph() {
        checkRep();
    }

    // checkRep uses assertions
    private void checkRep() {
        assert vertices != null : "vertices null";
        assert edges != null : "edges null";
        for (String v : vertices) {
            assert v != null : "null vertex label";
        }
        Set<String> seenPairs = new HashSet<>();
        for (Edge e : edges) {
            assert e != null : "null edge in list";
            e.checkRep();
            assert vertices.contains(e.getSource()) : "edge source not in vertices";
            assert vertices.contains(e.getTarget()) : "edge target not in vertices";
            assert e.getWeight() > 0 : "edge weight must be > 0";
            String pair = e.getSource() + "->" + e.getTarget();
            assert !seenPairs.contains(pair) : "duplicate edge for pair " + pair;
            seenPairs.add(pair);
        }
    }

    @Override
    public boolean add(String vertex) {
        if (vertex == null) {
            throw new NullPointerException("vertex label is null");
        }
        boolean added = vertices.add(vertex);
        checkRep();
        return added;
    }

    @Override
    public int set(String source, String target, int weight) {
        if (source == null || target == null) {
            throw new NullPointerException("source or target is null");
        }
        if (weight < 0) {
            throw new IllegalArgumentException("weight must be nonnegative");
        }

        // Ensure vertices exist for weight > 0 or when adding (spec requires creation)
        if (weight > 0) {
            vertices.add(source);
            vertices.add(target);
        }

        // find existing edge if any
        Edge found = null;
        int foundIndex = -1;
        for (int i = 0; i < edges.size(); i++) {
            Edge e = edges.get(i);
            if (e.getSource().equals(source) && e.getTarget().equals(target)) {
                found = e;
                foundIndex = i;
                break;
            }
        }

        if (weight == 0) {
            // remove edge if exists
            if (found != null) {
                int oldWeight = found.getWeight();
                edges.remove(foundIndex);
                checkRep();
                return oldWeight;
            } else {
                checkRep();
                return 0;
            }
        } else {
            // weight > 0: add or update
            if (found != null) {
                int oldWeight = found.getWeight();
                // replace with new Edge instance (Edge is immutable)
                edges.set(foundIndex, new Edge(source, target, weight));
                checkRep();
                return oldWeight;
            } else {
                edges.add(new Edge(source, target, weight));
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
        boolean removed = vertices.remove(vertex);
        if (!removed) {
            checkRep();
            return false;
        }
        // remove any edges involving vertex
        Iterator<Edge> it = edges.iterator();
        while (it.hasNext()) {
            Edge e = it.next();
            if (e.getSource().equals(vertex) || e.getTarget().equals(vertex)) {
                it.remove();
            }
        }
        checkRep();
        return true;
    }

    @Override
    public Set<String> vertices() {
        return new HashSet<>(vertices); // defensive copy
    }

    @Override
    public Map<String, Integer> sources(String target) {
        if (target == null) {
            throw new NullPointerException("target is null");
        }
        Map<String, Integer> result = new HashMap<>();
        for (Edge e : edges) {
            if (e.getTarget().equals(target)) {
                result.put(e.getSource(), e.getWeight());
            }
        }
        return result;
    }

    @Override
    public Map<String, Integer> targets(String source) {
        if (source == null) {
            throw new NullPointerException("source is null");
        }
        Map<String, Integer> result = new HashMap<>();
        for (Edge e : edges) {
            if (e.getSource().equals(source)) {
                result.put(e.getTarget(), e.getWeight());
            }
        }
        return result;
    }

    /**
     * Human-readable representation:
     * "Vertices: [A, B, C]; Edges: A->B:5, A->C:2, B->C:3"
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Vertices: ").append(vertices.toString()).append("; ");
        sb.append("Edges: ");
        List<String> parts = new ArrayList<>();
        for (Edge e : edges) {
            parts.add(e.getSource() + "->" + e.getTarget() + ":" + e.getWeight());
        }
        sb.append(String.join(", ", parts));
        return sb.toString();
    }

    /**
     * Immutable Edge class representing a directed, positive-weight edge.
     */
    public static class Edge {
        private final String source;
        private final String target;
        private final int weight;

        /**
         * Abstraction function:
         *   AF(source, target, weight) = directed edge from source to target with weight.
         *
         * Representation invariant:
         *   - source != null
         *   - target != null
         *   - weight > 0
         *
         * Safety from rep exposure:
         *   - fields are private and final
         *   - no methods expose internal mutable state (there is none)
         */
        public Edge(String source, String target, int weight) {
            if (source == null || target == null) {
                throw new NullPointerException("source or target null");
            }
            if (weight <= 0) {
                throw new IllegalArgumentException("weight must be > 0");
            }
            this.source = source;
            this.target = target;
            this.weight = weight;
            checkRep();
        }

        private void checkRep() {
            assert source != null;
            assert target != null;
            assert weight > 0;
        }

        public String getSource() {
            return source;
        }

        public String getTarget() {
            return target;
        }

        public int getWeight() {
            return weight;
        }

        @Override
        public String toString() {
            return source + "->" + target + ":" + weight;
        }
    }
}
