

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SegmentTest {
    private static Segment seg(double x1, double y1, double x2, double y2) {
        return new Segment(new Point(x1, y1), new Point(x2, y2));
    }

    @Test
    void lengthOfDiagonal() {
        assertEquals(Math.sqrt(32), seg(0, 0, 4, 4).length(), 1e-9);
    }

    @Test
    void crossingSegmentsGiveSinglePoint() {
        Shape r = seg(0, 0, 4, 4).intersection(seg(0, 4, 4, 0));
        assertTrue(r instanceof Point);
        assertEquals(new Point(2, 2), r);
    }

    @Test
    void touchingAtEndpointGivesPoint() {
        Shape r = seg(0, 0, 2, 2).intersection(seg(2, 2, 4, 0));
        assertEquals(new Point(2, 2), r);
    }

    @Test
    void disjointSegmentsDoNotIntersect() {
        assertNull(seg(0, 0, 1, 1).intersection(seg(2, 0, 3, 5)));
    }

    @Test
    void linesCrossOutsideSegments() {
        assertNull(seg(0, 0, 1, 1).intersection(seg(3, 0, 2, 1)));
    }

    @Test
    void parallelSegmentsDoNotIntersect() {
        assertNull(seg(0, 0, 4, 0).intersection(seg(0, 1, 4, 1)));
    }

    @Test
    void collinearOverlapGivesSegment() {
        Shape r = seg(0, 0, 4, 4).intersection(seg(2, 2, 6, 6));
        assertTrue(r instanceof Segment);
        Segment s = (Segment) r;
        assertEquals(Math.sqrt(8), s.length(), 1e-9);
        assertTrue(s.contains(new Point(3, 3)));
    }

    @Test
    void collinearDisjointGivesNull() {
        assertNull(seg(0, 0, 1, 1).intersection(seg(2, 2, 3, 3)));
    }

    @Test
    void collinearTouchingGivesPoint() {
        Shape r = seg(0, 0, 2, 2).intersection(seg(2, 2, 4, 4));
        assertEquals(new Point(2, 2), r);
    }

    @Test
    void containsPoint() {
        Segment s = seg(0, 0, 4, 4);
        assertTrue(s.contains(new Point(2, 2)));
        assertFalse(s.contains(new Point(5, 5)));
        assertFalse(s.contains(new Point(2, 3)));
    }
}
