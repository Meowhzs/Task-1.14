import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Панель отрисовки: два многоугольника A и B и результат операции над ними. */
public class GeometryPanel extends JPanel {

    private static final double WORLD_W = 12, WORLD_H = 9, PAD = 40;
    private static final Color COLOR_A = new Color(30, 100, 220);
    private static final Color COLOR_B = new Color(220, 50, 50);
    private static final Color COLOR_RES = new Color(30, 150, 70);

    private List<Point> a, b;
    private BooleanOperation op = new IntersectionOperation();
    private List<Point> dragList;
    private int dragIndex = -1;

    public GeometryPanel() {
        setPreferredSize(new Dimension(780, 620));
        setBackground(Color.WHITE);
        reset();
        MouseAdapter mouse = new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) { pick(e.getX(), e.getY()); }
            @Override public void mouseReleased(MouseEvent e) { dragList = null; dragIndex = -1; }
            @Override public void mouseDragged(MouseEvent e) {
                if (dragList == null) return;
                dragList.set(dragIndex, toWorld(e.getX(), e.getY()));
                repaint();
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
    }

    public void setOperation(BooleanOperation op) { this.op = op; repaint(); }


    public void reset() {
        a = new ArrayList<>(Arrays.asList(new Point(1, 1), new Point(7, 1), new Point(7, 4),
                new Point(4, 4), new Point(4, 8), new Point(1, 8)));
        b = new ArrayList<>(Arrays.asList(new Point(3, 2), new Point(9, 2), new Point(9, 6), new Point(3, 6)));
        repaint();
    }


    private double scale() {
        return Math.min((getWidth() - 2 * PAD) / WORLD_W, (getHeight() - 2 * PAD) / WORLD_H);
    }

    private double sx(double x) { return PAD + x * scale(); }
    private double sy(double y) { return getHeight() - PAD - y * scale(); }

    private Point toWorld(int px, int py) {
        double s = scale();
        double x = Math.round((px - PAD) / s * 10) / 10.0;
        double y = Math.round((getHeight() - PAD - py) / s * 10) / 10.0;
        return new Point(Math.max(0, Math.min(WORLD_W, x)), Math.max(0, Math.min(WORLD_H, y)));
    }

    private void pick(int px, int py) {
        double best = 14;
        for (List<Point> list : Arrays.asList(a, b))
            for (int i = 0; i < list.size(); i++) {
                double d = Math.hypot(sx(list.get(i).x) - px, sy(list.get(i).y) - py);
                if (d < best) { best = d; dragList = list; dragIndex = i; }
            }
    }



    private static boolean isSimple(List<Point> v) {
        int n = v.size();
        for (int i = 0; i < n; i++)
            for (int j = i + 2; j < n; j++) {
                if (i == 0 && j == n - 1) continue;
                Segment s1 = new Segment(v.get(i), v.get((i + 1) % n));
                Segment s2 = new Segment(v.get(j), v.get((j + 1) % n));
                if (s1.intersection(s2) != null) return false;
            }
        return true;
    }


    private Path2D path(List<Point> v) {
        Path2D p = new Path2D.Double();
        for (int i = 0; i < v.size(); i++) {
            if (i == 0) p.moveTo(sx(v.get(i).x), sy(v.get(i).y));
            else p.lineTo(sx(v.get(i).x), sy(v.get(i).y));
        }
        p.closePath();
        return p;
    }

    @Override protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        drawGrid(g);

        String error = null;
        Region result = null;
        double sa = 0, sb = 0;
        if (!isSimple(a)) error = "Многоугольник A самопересекается";
        else if (!isSimple(b)) error = "Многоугольник B самопересекается";
        else {
            try {
                Polygon pa = new Polygon(a), pb = new Polygon(b);
                sa = pa.area();
                sb = pb.area();
                result = pa.apply(op, pb);
            } catch (RuntimeException ex) {
                error = "Ошибка вычисления: " + ex.getMessage();
            }
        }

        fillAndStroke(g, new Area(path(a)), COLOR_A, 45);
        fillAndStroke(g, new Area(path(b)), COLOR_B, 45);

        if (result != null) {
            Area area = new Area();
            for (Polygon part : result.parts()) area.add(new Area(path(part.vertices())));
            fillAndStroke(g, area, COLOR_RES, 150);
        }

        drawVertices(g, a, "A", COLOR_A);
        drawVertices(g, b, "B", COLOR_B);
        drawInfo(g, error, result, sa, sb);
    }

    private void fillAndStroke(Graphics2D g, Area area, Color c, int alpha) {
        g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), alpha));
        g.fill(area);
        g.setColor(c);
        g.setStroke(new BasicStroke(2f));
        g.draw(area);
    }

    private void drawGrid(Graphics2D g) {
        g.setStroke(new BasicStroke(1f));
        g.setFont(getFont().deriveFont(10f));
        for (int x = 0; x <= WORLD_W; x++) {
            g.setColor(x == 0 ? Color.GRAY : new Color(230, 230, 230));
            g.draw(new Line2D.Double(sx(x), sy(0), sx(x), sy(WORLD_H)));
            g.setColor(Color.GRAY);
            g.drawString(String.valueOf(x), (float) sx(x) - 3, (float) sy(0) + 14);
        }
        for (int y = 0; y <= WORLD_H; y++) {
            g.setColor(y == 0 ? Color.GRAY : new Color(230, 230, 230));
            g.draw(new Line2D.Double(sx(0), sy(y), sx(WORLD_W), sy(y)));
            g.setColor(Color.GRAY);
            g.drawString(String.valueOf(y), (float) sx(0) - 16, (float) sy(y) + 4);
        }
    }

    private void drawVertices(Graphics2D g, List<Point> v, String name, Color c) {
        g.setFont(getFont().deriveFont(Font.BOLD, 12f));
        for (int i = 0; i < v.size(); i++) {
            double x = sx(v.get(i).x), y = sy(v.get(i).y);
            g.setColor(Color.WHITE);
            g.fill(new Ellipse2D.Double(x - 6, y - 6, 12, 12));
            g.setColor(c);
            g.setStroke(new BasicStroke(2f));
            g.draw(new Ellipse2D.Double(x - 6, y - 6, 12, 12));
            g.drawString(name + (i + 1), (float) x + 8, (float) y - 8);
        }
    }

    private void drawInfo(Graphics2D g, String error, Region result, double sa, double sb) {
        g.setFont(getFont().deriveFont(Font.BOLD, 14f));
        int y = 20;
        g.setColor(Color.BLACK);
        g.drawString("Операция: " + op, 10, y);
        if (error != null) {
            g.setColor(COLOR_B);
            g.drawString(error, 10, y + 20);
        } else {
            g.setColor(COLOR_A);
            g.drawString(String.format("S(A) = %.3f", sa), 10, y + 20);
            g.setColor(COLOR_B);
            g.drawString(String.format("S(B) = %.3f", sb), 150, y + 20);
            g.setColor(COLOR_RES);
            g.drawString(String.format("S(результат) = %.3f", result.area()), 290, y + 20);
        }
        g.setColor(Color.GRAY);
        g.setFont(getFont().deriveFont(12f));
        g.drawString("Перетаскивайте вершины мышью", 10, getHeight() - 8);
    }
}
