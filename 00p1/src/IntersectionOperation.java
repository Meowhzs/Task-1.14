import java.util.ArrayList;
import java.util.List;


public class IntersectionOperation extends AbstractBooleanOperation {
    public IntersectionOperation() { super("A ∩ B  (пересечение)"); }

    @Override public Region apply(Region a, Region b) {
        List<Polygon> res = new ArrayList<>();
        for (Polygon p : a.parts())
            for (Polygon q : b.parts()) {
                Polygon r = ConvexClipper.intersect(p, q);
                if (r != null) res.add(r);
            }
        return Region.fromParts(res);
    }
}
