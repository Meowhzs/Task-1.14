import java.util.ArrayList;
import java.util.List;

/** A \ B: из каждой части A последовательно вычитаются выпуклые части B. */
public class DifferenceOperation extends AbstractBooleanOperation {
    public DifferenceOperation() { super("A \\ B  (вычитание)"); }

    protected DifferenceOperation(String title) { super(title); }

    @Override public Region apply(Region a, Region b) {
        List<Polygon> cur = new ArrayList<>(a.parts());
        for (Polygon c : b.parts()) {
            List<Polygon> next = new ArrayList<>();
            for (Polygon p : cur) next.addAll(ConvexClipper.subtract(p, c));
            cur = next;
        }
        return Region.fromParts(cur);
    }
}
