

import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class BooleanOperationsTest {
    private static final double D = 1e-7;

    @Test
    void overlappingSquares() {
        Polygon a = PolygonTest.rect(0, 0, 4, 4), b = PolygonTest.rect(2, 2, 6, 6);
        assertEquals(4, a.intersection(b).area(), D);
        assertEquals(28, a.union(b).area(), D);
        assertEquals(12, a.difference(b).area(), D);
        assertEquals(12, b.difference(a).area(), D);
    }

    @Test
    void nonConvexAndSquare() {
        Polygon l = PolygonTest.lShape(), sq = PolygonTest.rect(1, 1, 3, 3);
        assertEquals(3, l.intersection(sq).area(), D);
        assertEquals(13, l.union(sq).area(), D);
        assertEquals(9, l.difference(sq).area(), D);
        assertEquals(1, sq.difference(l).area(), D);
    }

    @Test
    void uShapeAndHorizontalBar() {
        Polygon u = PolygonTest.uShape(), bar = PolygonTest.rect(-1, 3, 7, 4);
        assertEquals(4, u.intersection(bar).area(), D);
        assertEquals(20, u.difference(bar).area(), D);
    }

    @Test
    void disjointPolygons() {
        Polygon a = PolygonTest.rect(0, 0, 1, 1), b = PolygonTest.rect(5, 5, 6, 6);
        assertTrue(a.intersection(b).isEmpty());
        assertEquals(0, a.intersection(b).area(), D);
        assertEquals(2, a.union(b).area(), D);
        assertEquals(1, a.difference(b).area(), D);
    }

    @Test
    void containedPolygon() {
        Polygon big = PolygonTest.rect(0, 0, 10, 10), small = PolygonTest.rect(2, 2, 4, 4);
        assertEquals(4, big.intersection(small).area(), D);
        assertEquals(100, big.union(small).area(), D);
        assertEquals(96, big.difference(small).area(), D);
        assertEquals(0, small.difference(big).area(), D);
    }

    @Test
    void identicalPolygons() {
        Polygon a = PolygonTest.rect(0, 0, 4, 4), b = PolygonTest.rect(0, 0, 4, 4);
        assertEquals(16, a.intersection(b).area(), D);
        assertEquals(16, a.union(b).area(), D);
        assertEquals(0, a.difference(b).area(), D);
    }

    @Test
    void polygonsSharingAnEdgeHaveNoCommonArea() {
        Polygon a = PolygonTest.rect(0, 0, 2, 2), b = PolygonTest.rect(2, 0, 4, 2);
        assertEquals(0, a.intersection(b).area(), D);
        assertEquals(8, a.union(b).area(), D);
    }

    @Test
    void randomRectanglesMatchAnalyticAnswer() {
        Random rnd = new Random(42);
        for (int i = 0; i < 200; i++) {
            double ax = rnd.nextDouble() * 8, ay = rnd.nextDouble() * 8;
            double bx = rnd.nextDouble() * 8, by = rnd.nextDouble() * 8;
            double aw = 0.2 + rnd.nextDouble() * 4, ah = 0.2 + rnd.nextDouble() * 4;
            double bw = 0.2 + rnd.nextDouble() * 4, bh = 0.2 + rnd.nextDouble() * 4;
            Polygon a = PolygonTest.rect(ax, ay, ax + aw, ay + ah), b = PolygonTest.rect(bx, by, bx + bw, by + bh);

            double w = Math.max(0, Math.min(ax + aw, bx + bw) - Math.max(ax, bx));
            double h = Math.max(0, Math.min(ay + ah, by + bh) - Math.max(ay, by));
            double overlap = w * h;

            assertEquals(overlap, a.intersection(b).area(), D);
            assertEquals(aw * ah + bw * bh - overlap, a.union(b).area(), D);
            assertEquals(aw * ah - overlap, a.difference(b).area(), D);
            assertEquals(bw * bh - overlap, b.difference(a).area(), D);
        }
    }

    @Test
    void differenceAndIntersectionPartitionTheOriginal() {
        Polygon[] others = {PolygonTest.rect(1, 1, 3, 3), PolygonTest.rect(-1, -1, 1, 1), PolygonTest.rect(1, -1, 6, 6), PolygonTest.uShape()};
        Polygon l = PolygonTest.lShape();
        for (Polygon o : others)
            assertEquals(l.area(), l.difference(o).area() + l.intersection(o).area(), D);
    }

    // ---- группа объектов ----

    @Test
    void groupCountsOverlapOnce() {
        ShapeGroup g = new ShapeGroup(PolygonTest.rect(0, 0, 4, 4), PolygonTest.rect(2, 2, 6, 6),
                new Point(10, 10), new Segment(new Point(0, 0), new Point(4, 4)));
        assertEquals(28, g.area(), D);
    }

    @Test
    void nestedGroups() {
        ShapeGroup g = new ShapeGroup(new ShapeGroup(PolygonTest.rect(0, 0, 4, 4)), PolygonTest.rect(2, 2, 6, 6));
        assertEquals(28, g.area(), D);
    }

    @Test
    void emptyGroupAndZeroAreaObjects() {
        assertEquals(0, new ShapeGroup().area(), D);
        assertEquals(0, new ShapeGroup(new Point(1, 1), new Segment(new Point(0, 0), new Point(1, 1))).area(), D);
    }

    @Test
    void groupOperations() {
        ShapeGroup g = new ShapeGroup(PolygonTest.rect(0, 0, 4, 4), PolygonTest.rect(2, 2, 6, 6));
        Polygon window = PolygonTest.rect(1, 1, 5, 5);
        assertEquals(14, g.intersection(window).area(), D);
        assertEquals(14, g.difference(window).area(), D);
        assertEquals(28 + 16 - 14, g.union(window).area(), D);
    }
}
