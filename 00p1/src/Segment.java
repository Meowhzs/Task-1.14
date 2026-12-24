/** Отрезок на плоскости. */
public final class Segment extends GeometricObject {
    public final Point a, b;

    public Segment(Point a, Point b) {
        this.a = a;
        this.b = b;
    }

    public double length() { return a.distanceTo(b); }

    @Override public String getName() { return "Отрезок"; }

    @Override public double area() { return 0; }

    public boolean contains(Point p) {
        if (Math.abs(Point.cross(a, b, p)) > 1e-7) return false;
        return p.x >= Math.min(a.x, b.x) - EPS && p.x <= Math.max(a.x, b.x) + EPS
            && p.y >= Math.min(a.y, b.y) - EPS && p.y <= Math.max(a.y, b.y) + EPS;
    }

    /**
     * Пересечение двух отрезков.
     * @return null (нет пересечения), Point (одна точка) или Segment (общий участок).
     */
    public Shape intersection(Segment o) {
        double dx1 = b.x - a.x, dy1 = b.y - a.y;
        double dx2 = o.b.x - o.a.x, dy2 = o.b.y - o.a.y;
        double denom = dx1 * dy2 - dy1 * dx2;
        double cx = o.a.x - a.x, cy = o.a.y - a.y;

        if (Math.abs(denom) < EPS) {                       // параллельны
            if (Math.abs(cx * dy1 - cy * dx1) > 1e-7) return null; // не на одной прямой
            double len2 = dx1 * dx1 + dy1 * dy1;
            if (len2 < EPS) return o.contains(a) ? a : null;      // this вырожден в точку
            double t1 = (cx * dx1 + cy * dy1) / len2;
            double t2 = ((o.b.x - a.x) * dx1 + (o.b.y - a.y) * dy1) / len2;
            double lo = Math.max(0, Math.min(t1, t2)), hi = Math.min(1, Math.max(t1, t2));
            if (lo > hi + EPS) return null;
            Point p = new Point(a.x + dx1 * lo, a.y + dy1 * lo);
            if (hi - lo < EPS) return p;
            return new Segment(p, new Point(a.x + dx1 * hi, a.y + dy1 * hi));
        }
        double t = (cx * dy2 - cy * dx2) / denom;
        double u = (cx * dy1 - cy * dx1) / denom;
        if (t < -EPS || t > 1 + EPS || u < -EPS || u > 1 + EPS) return null;
        return new Point(a.x + dx1 * t, a.y + dy1 * t);
    }

    @Override public String toString() { return "[" + a + " - " + b + "]"; }
}
