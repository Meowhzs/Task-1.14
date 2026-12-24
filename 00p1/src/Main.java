
import java.util.Arrays;
import java.util.List;

/** Консоль */
public class Main {
    public static void main(String[] args) {
        System.out.println("=== Точки и отрезки ===");
        Segment s1 = new Segment(new Point(0, 0), new Point(4, 4));
        Segment s2 = new Segment(new Point(0, 4), new Point(4, 0));
        Segment s3 = new Segment(new Point(2, 2), new Point(6, 6));
        Segment s4 = new Segment(new Point(5, 0), new Point(9, 0));
        System.out.println("s1 ∩ s2 = " + s1.intersection(s2));
        System.out.println("s1 ∩ s3 = " + s1.intersection(s3) + "  (коллинеарное перекрытие)");
        System.out.println("s1 ∩ s4 = " + s1.intersection(s4));
        System.out.printf("Длина s1 = %.4f%n", s1.length());

        System.out.println("\n=== Выпуклые многоугольники ===");
        Polygon a = new Polygon(new Point(0, 0), new Point(4, 0), new Point(4, 4), new Point(0, 4));
        Polygon b = new Polygon(new Point(2, 2), new Point(6, 2), new Point(6, 6), new Point(2, 6));
        report(a, b);

        System.out.println("\n=== Невыпуклый (Г-образный) многоугольник и квадрат ===");
        Polygon l = new Polygon(new Point(0, 0), new Point(4, 0), new Point(4, 2),
                new Point(2, 2), new Point(2, 4), new Point(0, 4));
        Polygon sq = new Polygon(new Point(1, 1), new Point(3, 1), new Point(3, 3), new Point(1, 3));
        System.out.println("L выпуклый? " + l.isConvex() + ", площадь L = " + l.area());
        report(l, sq);

        System.out.println("\n=== Пересечение отрезка с границей многоугольника ===");
        Segment cut = new Segment(new Point(-1, 1), new Point(5, 1));
        System.out.println("Точки: " + l.intersectionPoints(cut));
        System.out.println("(2;1) внутри L? " + l.contains(new Point(2, 1)) + ", (3;3) внутри L? " + l.contains(new Point(3, 3)));

        System.out.println("\n=== Группа объектов ===");
        ShapeGroup group = new ShapeGroup(a, b, new Point(10, 10), s1);
        System.out.println(group + ", площадь объединения = " + group.area() + " (ожидается 28)");
        Polygon window = new Polygon(new Point(1, 1), new Point(5, 1), new Point(5, 5), new Point(1, 5));
        System.out.printf("group ∩ окно: %.4f%n", group.intersection(window).area());
        System.out.printf("group \\ окно: %.4f%n", group.difference(window).area());

        polymorphism();
        operations();
    }

    /** Один список Shape — разные классы; вызов area()/describe() выбирает нужную реализацию. */
    private static void polymorphism() {
        System.out.println("\n=== Полиморфизм: список Shape из объектов разных классов ===");
        List<Shape> shapes = Arrays.asList(
                new Point(1, 1),
                new Segment(new Point(0, 0), new Point(3, 4)),
                new Triangle(new Point(0, 0), new Point(4, 0), new Point(0, 3)),
                new Rectangle(0, 0, 4, 2),
                new Polygon(new Point(0, 0), new Point(4, 0), new Point(4, 2),
                        new Point(2, 2), new Point(2, 4), new Point(0, 4)),
                new ShapeGroup(new Rectangle(0, 0, 4, 4), new Rectangle(2, 2, 6, 6)));
        double total = 0;
        for (Shape s : shapes) {
            System.out.println(s.describe());
            total += s.area();
        }
        System.out.printf("Сумма площадей: %.3f%n", total);
    }

    /** Операции — объекты одного интерфейса; добавление новой операции не требует правок других классов. */
    private static void operations() {
        System.out.println("\n=== Операции как объекты (Rectangle A и Triangle B) ===");
        Polygon a = new Rectangle(0, 0, 4, 4);
        Polygon b = new Triangle(new Point(2, 0), new Point(6, 0), new Point(2, 4));
        List<BooleanOperation> ops = Arrays.asList(
                new IntersectionOperation(),
                new UnionOperation(),
                new DifferenceOperation(),
                new SwappedOperation("B \\ A  (вычитание)", new DifferenceOperation()),
                new SymmetricDifferenceOperation());
        for (BooleanOperation op : ops)
            System.out.printf("%-34s S = %.3f%n", op.getTitle(), a.apply(op, b).area());
    }

    private static void report(Polygon p, Polygon q) {
        System.out.printf("S(P)=%.4f  S(Q)=%.4f%n", p.area(), q.area());
        System.out.printf("P ∩ Q: %.4f%n", p.intersection(q).area());
        System.out.printf("P ∪ Q: %.4f%n", p.union(q).area());
        System.out.printf("P \\ Q: %.4f%n", p.difference(q).area());
        System.out.printf("Q \\ P: %.4f%n", q.difference(p).area());
    }
}
