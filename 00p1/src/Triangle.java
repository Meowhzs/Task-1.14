/** Треугольник — частный случай многоугольника (наследует всю логику Polygon). */
public class Triangle extends Polygon {
    public Triangle(Point a, Point b, Point c) { super(a, b, c); }

    @Override public String getName() { return "Треугольник"; }
}
