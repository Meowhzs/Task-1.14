

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ShapeHierarchyTest {
    private static final double D = 1e-7;

    @Test
    void triangleIsPolygon() {
        Triangle t = new Triangle(new Point(0, 0), new Point(4, 0), new Point(0, 3));
        assertTrue(t instanceof Polygon);
        assertEquals(6, t.area(), D);
        assertEquals(12, t.perimeter(), D);
    }

    @Test
    void rectangleDimensions() {
        Rectangle r = new Rectangle(4, 3, 0, 0);   // углы в «неправильном» порядке
        assertEquals(4, r.width(), D);
        assertEquals(3, r.height(), D);
        assertEquals(12, r.area(), D);
        assertEquals(4, r.vertices().size());
        assertTrue(r.isConvex());
    }

    @Test
    void inheritedShapesWorkInOperations() {
        Rectangle a = new Rectangle(0, 0, 4, 4), b = new Rectangle(2, 2, 6, 6);
        assertEquals(4, a.intersection(b).area(), D);
        assertEquals(28, a.union(b).area(), D);
        Triangle t = new Triangle(new Point(0, 0), new Point(4, 0), new Point(0, 3));
        assertEquals(4.5, t.intersection(new Rectangle(0, 0, 2, 3)).area(), D);
    }

    @Test
    void polymorphicListOfShapes() {
        List<Shape> shapes = Arrays.asList(
                new Point(1, 1),
                new Segment(new Point(0, 0), new Point(3, 4)),
                new Triangle(new Point(0, 0), new Point(4, 0), new Point(0, 3)),
                new Rectangle(0, 0, 4, 3));
        double total = 0;
        for (Shape s : shapes) total += s.area();
        assertEquals(18, total, D);
    }

    @Test
    void describeUsesOverriddenName() {
        assertTrue(new Point(0, 0).describe().contains("Точка"));
        assertTrue(new Triangle(new Point(0, 0), new Point(1, 0), new Point(0, 1)).describe().contains("Треугольник"));
        assertTrue(new Rectangle(0, 0, 1, 1).describe().contains("Прямоугольник"));
    }

    @Test
    void groupOfInheritedShapes() {
        ShapeGroup g = new ShapeGroup(new Rectangle(0, 0, 4, 4),
                new Triangle(new Point(2, 0), new Point(6, 0), new Point(2, 4)));
        assertEquals(18, g.area(), D);
    }

    @Test
    void operationsAsStrategies() {
        Region a = new Rectangle(0, 0, 4, 4).toRegion(), b = new Rectangle(2, 2, 6, 6).toRegion();
        assertEquals(4, new IntersectionOperation().apply(a, b).area(), D);
        assertEquals(28, new UnionOperation().apply(a, b).area(), D);
        assertEquals(12, new DifferenceOperation().apply(a, b).area(), D);
        assertEquals(12, new SwappedOperation("B \\ A", new DifferenceOperation()).apply(a, b).area(), D);
        assertEquals(24, new SymmetricDifferenceOperation().apply(a, b).area(), D);
    }

    @Test
    void customOperationCanBeAddedWithoutChangingLibrary() {
        BooleanOperation first = new BooleanOperation() {
            @Override public Region apply(Region a, Region b) { return a; }
            @Override public String getTitle() { return "только A"; }
        };
        Rectangle a = new Rectangle(0, 0, 4, 4);
        assertEquals(16, a.apply(first, new Rectangle(10, 10, 11, 11)).area(), D);
    }
}
