package graph;

import static org.junit.Assert.*;

import java.util.Map;
import java.util.Set;

import org.junit.Test;

/**
 * Tests for ConcreteVerticesGraph and its Vertex helper class.
 */
public class ConcreteVerticesGraphTest extends GraphInstanceTest {

    @Override
    public Graph<String> emptyInstance() {
        return new ConcreteVerticesGraph();
    }

    // ---------------- Vertex class tests ----------------

    @Test
    public void testVertexConstructorAndAccessors() {
        ConcreteVerticesGraph.Vertex v = new ConcreteVerticesGraph.Vertex("A");
        assertEquals("A", v.getLabel());
        assertTrue(v.targetsCopy().isEmpty());
        assertEquals("A->{}", v.toString());
    }

    @Test
    public void testVertexSetTarget() {
        ConcreteVerticesGraph.Vertex v = new ConcreteVerticesGraph.Vertex("A");
        v.setTarget("B", 3);
        assertEquals(Integer.valueOf(3), v.getTargetWeight("B"));
        Map<String, Integer> copy = v.targetsCopy();
        assertTrue(copy.containsKey("B"));
        assertEquals("A->{B=3}", v.toString());
    }

    @Test
    public void testVertexUpdateTarget() {
        ConcreteVerticesGraph.Vertex v = new ConcreteVerticesGraph.Vertex("A");
        v.setTarget("B", 5);
        v.setTarget("B", 7); // update weight
        assertEquals(Integer.valueOf(7), v.getTargetWeight("B"));
    }

    @Test
    public void testVertexRemoveTarget() {
        ConcreteVerticesGraph.Vertex v = new ConcreteVerticesGraph.Vertex("A");
        v.setTarget("B", 5);
        v.removeTarget("B");
        assertNull(v.getTargetWeight("B"));
        assertFalse(v.targetsCopy().containsKey("B"));
    }

    @Test(expected = NullPointerException.class)
    public void testVertexRejectNullLabel() {
        new ConcreteVerticesGraph.Vertex(null);
    }

    @Test(expected = NullPointerException.class)
    public void testVertexRejectNullTarget() {
        ConcreteVerticesGraph.Vertex v = new ConcreteVerticesGraph.Vertex("A");
        v.setTarget(null, 5);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testVertexRejectNonPositiveWeight() {
        ConcreteVerticesGraph.Vertex v = new ConcreteVerticesGraph.Vertex("A");
        v.setTarget("B", 0);
    }

    // ---------------- Graph methods tests ----------------

    @Test
    public void testAddVertex() {
        Graph<String> g = emptyInstance();
        assertTrue(g.add("A")); // added
        assertFalse(g.add("A")); // duplicate
        assertTrue(g.vertices().contains("A"));
    }

    @Test(expected = NullPointerException.class)
    public void testAddVertexRejectNull() {
        Graph<String> g = emptyInstance();
        g.add(null);
    }

    @Test
    public void testSetEdgeAddUpdateRemove() {
        Graph<String> g = emptyInstance();
        // add edge (auto-adds vertices)
        assertEquals(0, g.set("A", "B", 10));
        assertTrue(g.vertices().contains("A"));
        assertTrue(g.vertices().contains("B"));

        // update edge
        assertEquals(10, g.set("A", "B", 15));

        // remove edge
        assertEquals(15, g.set("A", "B", 0));
        assertFalse(g.targets("A").containsKey("B"));
    }

    @Test(expected = NullPointerException.class)
    public void testSetEdgeRejectNullSource() {
        Graph<String> g = emptyInstance();
        g.set(null, "B", 5);
    }

    @Test(expected = NullPointerException.class)
    public void testSetEdgeRejectNullTarget() {
        Graph<String> g = emptyInstance();
        g.set("A", null, 5);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSetEdgeRejectNegativeWeight() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", -5);
    }

    @Test
    public void testRemoveVertex() {
        Graph<String> g = emptyInstance();
        g.add("A");
        g.add("B");
        g.set("A", "B", 3);
        assertTrue(g.remove("A"));
        assertFalse(g.vertices().contains("A"));
        assertFalse(g.targets("A").containsKey("B"));
        assertFalse(g.sources("B").containsKey("A"));

        // remove non-existing vertex
        assertFalse(g.remove("C"));
    }

    @Test(expected = NullPointerException.class)
    public void testRemoveVertexRejectNull() {
        Graph<String> g = emptyInstance();
        g.remove(null);
    }

    @Test
    public void testVerticesReturnsCopy() {
        Graph<String> g = emptyInstance();
        g.add("A");
        Set<String> verts = g.vertices();
        verts.add("B"); // should not affect the graph
        assertFalse(g.vertices().contains("B"));
    }

    @Test
    public void testSourcesAndTargets() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 5);
        g.set("C", "B", 3);

        Map<String, Integer> sourcesB = g.sources("B");
        assertEquals(Integer.valueOf(5), sourcesB.get("A"));
        assertEquals(Integer.valueOf(3), sourcesB.get("C"));

        Map<String, Integer> targetsA = g.targets("A");
        assertEquals(Integer.valueOf(5), targetsA.get("B"));
    }

    @Test
    public void testToStringShowsVerticesAndEdges() {
        ConcreteVerticesGraph g = new ConcreteVerticesGraph();
        g.add("X");
        g.add("Y");
        g.set("X", "Y", 7);
        String s = g.toString();
        assertTrue(s.contains("Vertices:"));
        assertTrue(s.contains("Edges:"));
        assertTrue(s.contains("X->Y:7"));
    }
}
