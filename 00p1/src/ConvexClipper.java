import java.util.ArrayList;
import java.util.List;


final class ConvexClipper {
    private ConvexClipper() { }

    static Polygon intersect(Polygon p, Polygon q) {
        List<Point> cur = new ArrayList<>(p.vertices());
        List<Point> cv = q.vertices();
        for (int i = 0; i < cv.size() && !cur.isEmpty(); i++)
            cur = clip(cur, cv.get(i), cv.get((i + 1) % cv.size()), true);
        return make(cur);
    }

    static List<Polygon> subtract(Polygon p, Polygon c) {
        List<Polygon> out = new ArrayList<>();
        List<Point> rest = new ArrayList<>(p.vertices());
        List<Point> cv = c.vertices();
        for (int i = 0; i < cv.size() && !rest.isEmpty(); i++) {
            Point a = cv.get(i), b = cv.get((i + 1) % cv.size());
            Polygon outside = make(clip(rest, a, b, false));
            if (outside != null) out.add(outside);
            rest = clip(rest, a, b, true);
        }
        return out;
    }

    private static Polygon make(List<Point> pts) {
        if (pts.size() < 3) return null;
        Polygon p = new Polygon(pts);
        return p.area() > 1e-9 ? p : null;
    }

    private static List<Point> clip(List<Point> poly, Point a, Point b, boolean left) {
        List<Point> out = new ArrayList<>();
        double k = left ? 1 : -1;
        int n = poly.size();
        for (int i = 0; i < n; i++) {
            Point cur = poly.get(i), nxt = poly.get((i + 1) % n);
            double sc = k * Point.cross(a, b, cur), sn = k * Point.cross(a, b, nxt);
            boolean cin = sc >= -Shape.EPS, nin = sn >= -Shape.EPS;
            if (cin) out.add(cur);
            if (cin != nin) {
                double t = sc / (sc - sn);
                out.add(new Point(cur.x + (nxt.x - cur.x) * t, cur.y + (nxt.y - cur.y) * t));
            }
        }
        return out.size() < 3 ? new ArrayList<Point>() : out;
    }
}
