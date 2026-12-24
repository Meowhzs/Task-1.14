import java.util.*;

/** Простой (без самопересечений) многоугольник, выпуклый или невыпуклый. Вершины хранятся против часовой стрелки. */
public class Polygon extends AreaShape {
    private final List<Point> vertices;

    public Polygon(List<Point> points) {
        if (points.size() < 3) throw new IllegalArgumentException("Нужно минимум 3 вершины");
        List<Point> v = new ArrayList<>(points);
        if (signedArea(v) < 0) Collections.reverse(v);
        this.vertices = Collections.unmodifiableList(v);
    }

    public Polygon(Point... points) { this(Arrays.asList(points)); }

    public List<Point> vertices() { return vertices; }

    private static double signedArea(List<Point> v) {
        double s = 0;
        for (int i = 0; i < v.size(); i++) {
            Point p = v.get(i), q = v.get((i + 1) % v.size());
            s += p.x * q.y - q.x * p.y;
        }
        return s / 2;
    }

    /** Площадь по формуле Гаусса (шнуровки). */
    @Override public double area() { return Math.abs(signedArea(vertices)); }

    public double perimeter() {
        double s = 0;
        for (int i = 0; i < vertices.size(); i++)
            s += vertices.get(i).distanceTo(vertices.get((i + 1) % vertices.size()));
        return s;
    }

    public List<Segment> edges() {
        List<Segment> e = new ArrayList<>();
        for (int i = 0; i < vertices.size(); i++)
            e.add(new Segment(vertices.get(i), vertices.get((i + 1) % vertices.size())));
        return e;
    }

    public boolean isConvex() {
        int n = vertices.size();
        for (int i = 0; i < n; i++)
            if (Point.cross(vertices.get(i), vertices.get((i + 1) % n), vertices.get((i + 2) % n)) < -EPS) return false;
        return true;
    }

    /** Принадлежность точки многоугольнику (включая границу). */
    public boolean contains(Point p) {
        for (Segment e : edges()) if (e.contains(p)) return true;
        boolean in = false;
        int n = vertices.size();
        for (int i = 0, j = n - 1; i < n; j = i++) {
            Point a = vertices.get(i), b = vertices.get(j);
            if ((a.y > p.y) != (b.y > p.y) && p.x < (b.x - a.x) * (p.y - a.y) / (b.y - a.y) + a.x) in = !in;
        }
        return in;
    }

    /** Разбиение на выпуклые части (триангуляция методом отсечения ушей). */
    public List<Polygon> convexParts() {
        if (isConvex()) return Collections.singletonList(this);
        List<Point> v = new ArrayList<>(vertices);
        List<Polygon> res = new ArrayList<>();
        while (v.size() > 3) {
            boolean found = false;
            for (int i = 0; i < v.size() && !found; i++) {
                Point pr = v.get((i + v.size() - 1) % v.size()), cu = v.get(i), nx = v.get((i + 1) % v.size());
                double c = Point.cross(pr, cu, nx);
                if (Math.abs(c) < EPS) { v.remove(i); found = true; continue; } // лишняя коллинеарная вершина
                if (c < 0) continue;                                            // вогнутая вершина
                boolean empty = true;
                for (Point p : v) {
                    if (p == pr || p == cu || p == nx) continue;
                    if (Point.cross(pr, cu, p) >= -EPS && Point.cross(cu, nx, p) >= -EPS
                            && Point.cross(nx, pr, p) >= -EPS) { empty = false; break; }
                }
                if (empty) { res.add(new Polygon(pr, cu, nx)); v.remove(i); found = true; }
            }
            if (!found) throw new IllegalStateException("Многоугольник самопересекающийся или вырожденный");
        }
        if (v.size() == 3 && Math.abs(Point.cross(v.get(0), v.get(1), v.get(2))) > EPS)
            res.add(new Polygon(v));
        return res;
    }

    @Override public Region toRegion() { return Region.of(this); }

    /** Точки пересечения границы многоугольника с отрезком (без повторов). */
    public List<Point> intersectionPoints(Segment s) {
        Set<Point> res = new LinkedHashSet<>();
        for (Segment e : edges()) {
            Shape r = e.intersection(s);
            if (r instanceof Point) res.add((Point) r);
            else if (r instanceof Segment) { Segment g = (Segment) r; res.add(g.a); res.add(g.b); }
        }
        return new ArrayList<>(res);
    }

    @Override public String getName() { return "Многоугольник"; }

    @Override public String toString() { return "Polygon" + vertices; }
}
