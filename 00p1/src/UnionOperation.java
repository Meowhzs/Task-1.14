import java.util.ArrayList;
import java.util.List;

/** A ∪ B = A + (B \ A): части не перекрываются. */
public class UnionOperation extends AbstractBooleanOperation {
    public UnionOperation() { super("A ∪ B  (объединение)"); }

    @Override public Region apply(Region a, Region b) {
        List<Polygon> res = new ArrayList<>(a.parts());
        res.addAll(new DifferenceOperation().apply(b, a).parts());
        return Region.fromParts(res);
    }
}
