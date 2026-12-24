public abstract class AreaShape extends GeometricObject {

    @Override public abstract Region toRegion();

    /** Применить любую операцию (паттерн «Стратегия») к этому объекту и другому. */
    public Region apply(BooleanOperation op, Shape other) {
        return op.apply(toRegion(), other.toRegion());
    }

    public Region intersection(Shape other) { return apply(new IntersectionOperation(), other); }
    public Region union(Shape other)        { return apply(new UnionOperation(), other); }
    public Region difference(Shape other)   { return apply(new DifferenceOperation(), other); }
}
