import java.util.Arrays;
import java.util.List;

/** Прямоугольник со сторонами, параллельными осям. Наследует Polygon и переопределяет вычисление площади. */
public class Rectangle extends Polygon {
    private final double width, height;

    public Rectangle(double x1, double y1, double x2, double y2) {
        super(corners(x1, y1, x2, y2));
        this.width = Math.abs(x2 - x1);
        this.height = Math.abs(y2 - y1);
    }

    private static List<Point> corners(double x1, double y1, double x2, double y2) {
        double minX = Math.min(x1, x2), maxX = Math.max(x1, x2);
        double minY = Math.min(y1, y2), maxY = Math.max(y1, y2);
        return Arrays.asList(new Point(minX, minY), new Point(maxX, minY),
                new Point(maxX, maxY), new Point(minX, maxY));
    }

    public double width()  { return width; }
    public double height() { return height; }

    @Override public double area() { return width * height; }

    @Override public String getName() { return "Прямоугольник"; }
}
