import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;

public class MiniCalculator extends JFrame {
    private final JTextField display;
    private double firstOperand = 0;
    private String operator = "";
    private boolean startNewNumber = true;

    public MiniCalculator() {
        super("Мини-калькулятор");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(320, 420);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        display = new JTextField("0");
        display.setEditable(false);
        display.setHorizontalAlignment(JTextField.RIGHT);
        display.setFont(new Font("SansSerif", Font.BOLD, 28));
        display.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        add(display, BorderLayout.NORTH);

        JPanel buttonsPanel = new JPanel(new GridLayout(5, 4, 6, 6));
        buttonsPanel.setBorder(BorderFactory.createEmptyBorder(0, 8, 8, 8));

        String[] labels = {
            "7", "8", "9", "/",
            "4", "5", "6", "*",
            "1", "2", "3", "-",
            "0", ".", "=", "+",
            "C"
        };

        for (String text : labels) {
            JButton btn = new JButton(text);
            btn.setFont(new Font("SansSerif", Font.BOLD, 20));
            btn.addActionListener(e -> handleButton(text));
            buttonsPanel.add(btn);
        }

        add(buttonsPanel, BorderLayout.CENTER);
    }

    private void handleButton(String cmd) {
        if ("0123456789.".contains(cmd)) {
            appendDigit(cmd);
        } else if ("+-*/".contains(cmd)) {
            selectOperator(cmd);
        } else if ("=".equals(cmd)) {
            calculateResult();
        } else if ("C".equals(cmd)) {
            clearAll();
        }
    }

    private void appendDigit(String digit) {
        if (startNewNumber) {
            display.setText(".".equals(digit) ? "0." : digit);
            startNewNumber = false;
        } else {
            if (".".equals(digit) && display.getText().contains(".")) {
                return;
            }
            display.setText(display.getText() + digit);
        }
    }

    private void selectOperator(String op) {
        try {
            firstOperand = Double.parseDouble(display.getText());
            operator = op;
            startNewNumber = true;
        } catch (NumberFormatException ex) {
            clearAll();
        }
    }

    private void calculateResult() {
        if (operator.isEmpty()) {
            return;
        }
        try {
            double secondOperand = Double.parseDouble(display.getText());
            double result;
            switch (operator) {
                case "+":
                    result = firstOperand + secondOperand;
                    break;
                case "-":
                    result = firstOperand - secondOperand;
                    break;
                case "*":
                    result = firstOperand * secondOperand;
                    break;
                case "/":
                    if (secondOperand == 0) {
                        display.setText("Ошибка: / 0");
                        operator = "";
                        startNewNumber = true;
                        return;
                    }
                    result = firstOperand / secondOperand;
                    break;
                default:
                    return;
            }
            if (result == (long) result) {
                display.setText(String.valueOf((long) result));
            } else {
                display.setText(String.valueOf(result));
            }
            operator = "";
            startNewNumber = true;
        } catch (NumberFormatException ex) {
            clearAll();
        }
    }

    private void clearAll() {
        display.setText("0");
        firstOperand = 0;
        operator = "";
        startNewNumber = true;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MiniCalculator calc = new MiniCalculator();
            calc.setVisible(true);
        });
    }
}
