import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Произвольная плоская область (результат булевых операций), хранится как набор
 * попарно непересекающихся (по внутренности) выпуклых многоугольников.
 */
public final class Region extends AreaShape {
    private final List<Polygon> parts;

    private Region(List<Polygon> parts) { this.parts = Collections.unmodifiableList(parts); }

    public static Region empty() { return new Region(new ArrayList<Polygon>()); }

    public static Region of(Polygon p) { return new Region(new ArrayList<>(p.convexParts())); }

    /** Область из готовых выпуклых частей (они не должны перекрываться). */
    public static Region fromParts(List<Polygon> convexParts) { return new Region(new ArrayList<>(convexParts)); }

    public List<Polygon> parts() { return parts; }
    public boolean isEmpty() { return parts.isEmpty(); }

    @Override public String getName() { return "Область"; }

    @Override public double area() {
        double s = 0;
        for (Polygon p : parts) s += p.area();
        return s;
    }

    @Override public Region toRegion() { return this; }

    @Override public String toString() {
        return String.format("Region[частей=%d, площадь=%.4f]", parts.size(), area());
    }
}
