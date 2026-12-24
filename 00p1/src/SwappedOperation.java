/** Декоратор: применяет другую операцию, поменяв аргументы местами (например, B \ A). */
public class SwappedOperation extends AbstractBooleanOperation {
    private final BooleanOperation inner;

    public SwappedOperation(String title, BooleanOperation inner) {
        super(title);
        this.inner = inner;
    }

    @Override public Region apply(Region a, Region b) { return inner.apply(b, a); }
}
