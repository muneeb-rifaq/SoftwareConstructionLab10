package graph;

import static org.junit.Assert.*;
import org.junit.Test;

import java.util.*;

public class ConcreteEdgesGraphTest {

    // Utility to create a fresh empty graph
    private Graph<String> emptyInstance() {
        return new ConcreteEdgesGraph();
    }

    // --- Test vertices() ---

    @Test
    public void testInitialVerticesEmpty() {
        Graph<String> g = emptyInstance();
        assertTrue(g.vertices().isEmpty());
    }

    @Test
    public void testAddVertex() {
        Graph<String> g = emptyInstance();
        assertTrue(g.add("A"));
        assertFalse(g.add("A"));
        assertTrue(g.vertices().contains("A"));
    }

    // --- Test add/remove vertices ---

    @Test
    public void testRemoveVertex() {
        Graph<String> g = emptyInstance();
        g.add("A");
        assertTrue(g.remove("A"));
        assertFalse(g.remove("A")); // already removed
        assertFalse(g.vertices().contains("A"));
    }

    // --- Test set() ---

    @Test
    public void testSetAddEdgeCreatesVertices() {
        Graph<String> g = emptyInstance();
        assertEquals(0, g.set("A", "B", 5)); // new edge
        assertTrue(g.vertices().contains("A"));
        assertTrue(g.vertices().contains("B"));
    }

    @Test
    public void testSetUpdateEdge() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 5);
        assertEquals(5, g.set("A", "B", 10)); // updated
        Map<String,Integer> targets = g.targets("A");
        assertEquals((Integer)10, targets.get("B"));
    }

    @Test
    public void testSetDeleteEdge() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 5);
        assertEquals(5, g.set("A", "B", 0)); // deleted
        assertTrue(g.targets("A").isEmpty());
    }

    // --- Test sources() / targets() ---

    @Test
    public void testSources() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 3);
        g.set("C", "B", 2);

        Map<String,Integer> s = g.sources("B");
        assertEquals(2, s.size());
        assertEquals((Integer)3, s.get("A"));
        assertEquals((Integer)2, s.get("C"));
    }

    @Test
    public void testTargets() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 3);
        g.set("A", "C", 2);

        Map<String,Integer> t = g.targets("A");
        assertEquals(2, t.size());
        assertEquals((Integer)3, t.get("B"));
        assertEquals((Integer)2, t.get("C"));
    }

    // --- Exception tests ---

    @Test(expected = NullPointerException.class)
    public void testAddNullVertex() {
        Graph<String> g = emptyInstance();
        g.add(null);
    }

    @Test(expected = NullPointerException.class)
    public void testSetNullSource() {
        Graph<String> g = emptyInstance();
        g.set(null, "B", 4);
    }

    @Test(expected = NullPointerException.class)
    public void testSetNullTarget() {
        Graph<String> g = emptyInstance();
        g.set("A", null, 4);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSetNegativeWeight() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", -1);
    }
}
