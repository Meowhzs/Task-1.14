/**
 * Базовый класс всех объектов. Содержит общее поведение: описание и «пустую» область
 * (для объектов без площади — точек и отрезков).
 */
public abstract class GeometricObject implements Shape {

    @Override public Region toRegion() { return Region.empty(); }

    @Override public String describe() {
        return String.format("%-14s площадь = %.3f", getName(), area());
    }
}
