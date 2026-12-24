import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;

/** Графическая демонстрация библиотеки (Swing) */
public class GeometryApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            GeometryPanel panel = new GeometryPanel();

            BooleanOperation[] operations = {
                    new IntersectionOperation(),
                    new UnionOperation(),
                    new DifferenceOperation(),
                    new SwappedOperation("B \\ A  (вычитание)", new DifferenceOperation()),
                    new SymmetricDifferenceOperation()   // добавлена без изменения остального кода
            };
            JComboBox<BooleanOperation> combo = new JComboBox<>(operations);
            combo.addActionListener(e -> panel.setOperation((BooleanOperation) combo.getSelectedItem()));

            JButton reset = new JButton("Сбросить");
            reset.addActionListener(e -> panel.reset());

            JPanel top = new JPanel();
            top.add(new JLabel("Операция:"));
            top.add(combo);
            top.add(reset);

            JFrame frame = new JFrame("Геометрия на плоскости");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.add(top, BorderLayout.NORTH);
            frame.add(panel, BorderLayout.CENTER);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
