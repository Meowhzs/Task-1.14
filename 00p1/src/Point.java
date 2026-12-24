/** Точка на плоскости (неизменяемая). */
public final class Point extends GeometricObject {
    public final double x, y;

    public Point(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public double distanceTo(Point o) {
        return Math.hypot(x - o.x, y - o.y);
    }

    /** Ориентированная площадь параллелограмма (a-o)x(b-o): >0 если o->a->b поворот влево. */
    public static double cross(Point o, Point a, Point b) {
        return (a.x - o.x) * (b.y - o.y) - (a.y - o.y) * (b.x - o.x);
    }

    @Override public String getName() { return "Точка"; }

    @Override public double area() { return 0; }

    @Override public boolean equals(Object obj) {
        if (!(obj instanceof Point)) return false;
        Point p = (Point) obj;
        return Math.abs(x - p.x) < EPS && Math.abs(y - p.y) < EPS;
    }

    @Override public int hashCode() {
        return Long.hashCode(Math.round(x * 1e6)) * 31 + Long.hashCode(Math.round(y * 1e6));
    }

    @Override public String toString() {
        return String.format("(%.3f; %.3f)", x, y);
    }
}
