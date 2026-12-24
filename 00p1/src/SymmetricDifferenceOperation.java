import java.util.ArrayList;
import java.util.List;


public class SymmetricDifferenceOperation extends AbstractBooleanOperation {
    public SymmetricDifferenceOperation() { super("A Δ B  (симметрическая разность)"); }

    @Override public Region apply(Region a, Region b) {
        DifferenceOperation diff = new DifferenceOperation();
        List<Polygon> res = new ArrayList<>(diff.apply(a, b).parts());
        res.addAll(diff.apply(b, a).parts());
        return Region.fromParts(res);
    }
}
