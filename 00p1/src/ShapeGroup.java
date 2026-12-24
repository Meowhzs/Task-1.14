import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Группа объектов (паттерн «Компоновщик»): может содержать точки, отрезки, многоугольники и другие группы. */
public final class ShapeGroup extends AreaShape {
    private final List<Shape> items = new ArrayList<>();

    public ShapeGroup(Shape... shapes) { items.addAll(Arrays.asList(shapes)); }

    public ShapeGroup add(Shape s) { items.add(s); return this; }
    public List<Shape> items() { return Collections.unmodifiableList(items); }

    @Override public String getName() { return "Группа"; }

    /** Объединение всех областей группы (перекрытия учитываются один раз). */
    @Override public Region toRegion() {
        BooleanOperation union = new UnionOperation();
        Region r = Region.empty();
        for (Shape s : items) r = union.apply(r, s.toRegion());
        return r;
    }

    @Override public double area() { return toRegion().area(); }

    @Override public String toString() { return "ShapeGroup(" + items.size() + " объектов)"; }
}
