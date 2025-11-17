/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import static org.junit.Assert.*;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

import org.junit.Test;



public abstract class GraphInstanceTest {
    
    
    //TESTING STRATEGY
    /*
     * 
     * add(vertex):
     *  - Add new vertex to empty graph
     *  - Add multiple vertices
     *  - Attempt to add an existing vertex (expect false)
     * 
     * remove(vertex):
     *  - Remove existing vertex (no edges)
     *  - Remove vertex that is source/target of edges (all edges removed)
     *  - Remove non-existing vertex (expect false)
     * 
     * For set(source, target, weight):
     *  Partition weight:
     *      - weight > 0 and edge does not exist → add new edge
     *      - weight > 0 and edge exists → update weight
     *      - weight = 0 → remove edge if exists
     *
     *  Partition vertices:
     *      - source/target exist
     *      - source/target do not exist (must be created automatically)
     * 
     * For vertices():
     *  - Empty graph
     *  - After adding vertices
     *  - After removing vertices
     * 
     * For sources(target):
     *  - No incoming edges
     *  - One incoming edge
     *  - Multiple incoming edges
     * 
     * For targets(source):
     *  - No outgoing edges
     *  - One outgoing edge
     *  - Multiple outgoing edges
     * 
     * Combinations:
     *  - Edges updated then deleted
     *  - Removing vertex removes all related edges
     */
    
    /**
     * Overridden by implementation-specific test classes.
     * 
     * @return a new empty graph of the particular implementation being tested
     */
    public abstract Graph<String> emptyInstance();
    
    @Test(expected=AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }
    
    @Test
    public void testInitialVerticesEmpty() {
        assertEquals("expected new graph to have no vertices",
                Collections.emptySet(), emptyInstance().vertices());
    }
    
    //ADD VERTEX TESTS

    @Test
    public void testAddVertices() {
        Graph<String> g = emptyInstance();
        assertTrue(g.add("A"));
        assertTrue(g.add("B"));
        assertEquals(Set.of("A", "B"), g.vertices());
    }

    @Test
    public void testAddDuplicateVertex() {
        Graph<String> g = emptyInstance();
        assertTrue(g.add("A"));
        assertFalse(g.add("A")); // duplicate
        assertEquals(Set.of("A"), g.vertices());
    }

    //REMOVE VERTEX TESTS:
    
    @Test
    public void testRemoveExistingVertex() {
        Graph<String> g = emptyInstance();
        g.add("A");
        assertTrue(g.remove("A"));
        assertFalse(g.vertices().contains("A"));
    }

    @Test
    public void testRemoveNonExistingVertex() {
        Graph<String> g = emptyInstance();
        assertFalse(g.remove("X"));
    }

    @Test
    public void testRemoveVertexAlsoRemovesEdges() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 5);
        g.set("C", "A", 3);
        
        assertTrue(g.remove("A"));
        
        assertFalse(g.vertices().contains("A"));
        assertTrue(g.sources("B").isEmpty()); // A→B removed
        assertTrue(g.targets("C").isEmpty()); // C→A removed
    }

    //SET EDGE TESTS

    @Test
    public void testSetCreatesVertices() {
        Graph<String> g = emptyInstance();
        
        assertEquals(0, g.set("A", "B", 5));
        assertTrue(g.vertices().contains("A"));
        assertTrue(g.vertices().contains("B"));
        assertEquals(Integer.valueOf(5), g.targets("A").get("B"));
    }

    @Test
    public void testSetUpdatesWeight() {
        Graph<String> g = emptyInstance();
        
        g.set("A", "B", 5);
        assertEquals(5, g.set("A", "B", 10)); // old weight returned
        assertEquals(Integer.valueOf(10), g.targets("A").get("B"));
    }

    @Test
    public void testSetDeletesEdge() {
        Graph<String> g = emptyInstance();
        
        g.set("A", "B", 5);
        assertEquals(5, g.set("A", "B", 0)); // delete edge
        assertFalse(g.targets("A").containsKey("B"));
    }

    //SOURCES / TARGETS TESTS

    @Test
    public void testSources() {
        Graph<String> g = emptyInstance();
        
        g.set("X", "Y", 5);
        g.set("Z", "Y", 10);
        
        Map<String, Integer> sources = g.sources("Y");
        assertEquals(Integer.valueOf(5), sources.get("X"));
        assertEquals(Integer.valueOf(10), sources.get("Z"));
        assertEquals(2, sources.size());
    }

    @Test
    public void testTargets() {
        Graph<String> g = emptyInstance();
        
        g.set("A", "B", 2);
        g.set("A", "C", 4);
        
        Map<String, Integer> targets = g.targets("A");
        assertEquals(Integer.valueOf(2), targets.get("B"));
        assertEquals(Integer.valueOf(4), targets.get("C"));
        assertEquals(2, targets.size());
    }

    @Test
    public void testSourcesEmptyWhenNoIncomingEdges() {
        Graph<String> g = emptyInstance();
        g.add("A");
        assertTrue(g.sources("A").isEmpty());
    }

    @Test
    public void testTargetsEmptyWhenNoOutgoingEdges() {
        Graph<String> g = emptyInstance();
        g.add("A");
        assertTrue(g.targets("A").isEmpty());
    }
}
