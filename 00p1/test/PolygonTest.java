

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PolygonTest {
    static Polygon rect(double x1, double y1, double x2, double y2) {
        return new Polygon(new Point(x1, y1), new Point(x2, y1), new Point(x2, y2), new Point(x1, y2));
    }

    static Polygon lShape() {
        return new Polygon(new Point(0, 0), new Point(4, 0), new Point(4, 2),
                new Point(2, 2), new Point(2, 4), new Point(0, 4));
    }

    static Polygon uShape() {
        return new Polygon(new Point(0, 0), new Point(6, 0), new Point(6, 5), new Point(4, 5),
                new Point(4, 2), new Point(2, 2), new Point(2, 5), new Point(0, 5));
    }

    @Test
    void areaAndPerimeterOfSquare() {
        assertEquals(16, rect(0, 0, 4, 4).area(), 1e-9);
        assertEquals(16, rect(0, 0, 4, 4).perimeter(), 1e-9);
    }

    @Test
    void areaDoesNotDependOnVertexOrder() {
        Polygon clockwise = new Polygon(new Point(0, 0), new Point(0, 4), new Point(4, 4), new Point(4, 0));
        assertEquals(16, clockwise.area(), 1e-9);
    }

    @Test
    void triangle() {
        Polygon t = new Polygon(new Point(0, 0), new Point(4, 0), new Point(0, 3));
        assertEquals(6, t.area(), 1e-9);
        assertEquals(12, t.perimeter(), 1e-9);
    }

    @Test
    void nonConvexAreas() {
        assertEquals(12, lShape().area(), 1e-9);
        assertEquals(24, uShape().area(), 1e-9);
    }

    @Test
    void convexity() {
        assertTrue(rect(0, 0, 4, 4).isConvex());
        assertFalse(lShape().isConvex());
        assertFalse(uShape().isConvex());
    }

    @Test
    void containsPoint() {
        Polygon l = lShape();
        assertTrue(l.contains(new Point(1, 3)));
        assertTrue(l.contains(new Point(3, 1)));
        assertFalse(l.contains(new Point(3, 3)));   // «вырез» буквы Г
        assertFalse(l.contains(new Point(5, 5)));
        assertTrue(l.contains(new Point(4, 1)));    // граница
        assertTrue(l.contains(new Point(0, 0)));    // вершина
    }

    @Test
    void convexPolygonIsItsOwnConvexPart() {
        assertEquals(1, rect(0, 0, 1, 1).convexParts().size());
    }

    @Test
    void triangulationOfLShape() {
        List<Polygon> parts = lShape().convexParts();
        assertEquals(4, parts.size());                 // n - 2 треугольника
        double sum = 0;
        for (Polygon p : parts) {
            assertTrue(p.isConvex());
            sum += p.area();
        }
        assertEquals(12, sum, 1e-9);
    }

    @Test
    void triangulationOfUShape() {
        double sum = 0;
        for (Polygon p : uShape().convexParts()) sum += p.area();
        assertEquals(24, sum, 1e-9);
    }

    @Test
    void tooFewVerticesRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Polygon(new Point(0, 0), new Point(1, 1)));
    }

    @Test
    void segmentCrossingBoundary() {
        List<Point> pts = lShape().intersectionPoints(new Segment(new Point(-1, 1), new Point(5, 1)));
        assertEquals(2, pts.size());
        assertTrue(pts.contains(new Point(0, 1)));
        assertTrue(pts.contains(new Point(4, 1)));
    }
}
