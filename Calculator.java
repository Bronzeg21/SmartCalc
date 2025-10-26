import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class Calculator extends JFrame implements ActionListener {
    private JTextField display;
    private double firstNumber;
    private String operator;
    private boolean operatorClicked;

    public Calculator() {
        setTitle("Calculator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        setResizable(false);

        // Display panel
        display = new JTextField();
        display.setFont(new Font("Arial", Font.BOLD, 28));
        display.setHorizontalAlignment(JTextField.RIGHT);
        display.setPreferredSize(new Dimension(350, 70));
        display.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        display.setBackground(new Color(240, 240, 240));
        display.setEditable(false);
        display.setText("0");

        // Button panel
        JPanel buttonPanel = createButtonPanel();

        add(display, BorderLayout.NORTH);
        add(buttonPanel, BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new GridLayout(5, 4, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        panel.setBackground(new Color(245, 245, 245));

        // Button definitions: [Label, Action]
        String[][] buttons = {
            {"C", "clear"}, {"←", "backspace"}, {"%", "%"}, {"/", "/"},
            {"7", "7"}, {"8", "8"}, {"9", "9"}, {"*", "*"},
            {"4", "4"}, {"5", "5"}, {"6", "6"}, {"-", "-"},
            {"1", "1"}, {"2", "2"}, {"3", "3"}, {"+", "+"},
            {"±", "negate"}, {"0", "0"}, {".", "."}, {"=", "="}
        };

        for (String[] btn : buttons) {
            JButton button = createButton(btn[0], btn[1]);
            panel.add(button);
        }

        return panel;
    }

    private JButton createButton(String label, String action) {
        JButton button = new JButton(label);
        button.setFont(new Font("Segoe UI", Font.BOLD, 18));
        button.setFocusPainted(false);
        button.setBorderPainted(true);
        button.addActionListener(this);
        button.setActionCommand(action);

        // Set colors based on button type
        if (label.equals("=")) {
            button.setBackground(new Color(100, 149, 237)); // Cornflower blue
            button.setForeground(Color.WHITE);
        } else if (isOperator(label)) {
            button.setBackground(new Color(255, 160, 122)); // Light salmon
            button.setForeground(Color.BLACK);
        } else if (label.equals("C") || label.equals("←")) {
            button.setBackground(new Color(255, 182, 193)); // Light pink
            button.setForeground(Color.BLACK);
        } else if (label.equals("%") || label.equals("±")) {
            button.setBackground(new Color(230, 230, 230));
        } else {
            button.setBackground(Color.WHITE);
        }

        // Add hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(button.getBackground().darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                if (label.equals("=")) {
                    button.setBackground(new Color(100, 149, 237));
                } else if (isOperator(label)) {
                    button.setBackground(new Color(255, 160, 122));
                } else if (label.equals("C") || label.equals("←")) {
                    button.setBackground(new Color(255, 182, 193));
                } else if (label.equals("%") || label.equals("±")) {
                    button.setBackground(new Color(230, 230, 230));
                } else {
                    button.setBackground(Color.WHITE);
                }
            }
        });

        return button;
    }

    private boolean isOperator(String label) {
        return label.equals("+") || label.equals("-") || label.equals("*") || label.equals("/");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String command = e.getActionCommand();

        if (command.equals("clear")) {
            clear();
        } else if (command.equals("backspace")) {
            backspace();
        } else if (command.equals("=")) {
            calculate();
        } else if (command.equals("negate")) {
            negate();
        } else if (command.matches("[0-9]")) {
            numberClick(command);
        } else if (command.equals(".")) {
            decimalClick();
        } else if (command.equals("%")) {
            percentage();
        } else if (isOperator(command)) {
            operatorClick(command);
        }
    }

    private void clear() {
        display.setText("0");
        operator = null;
        operatorClicked = false;
    }

    private void backspace() {
        String text = display.getText();
        if (text.length() > 1 && !text.equals("0")) {
            display.setText(text.substring(0, text.length() - 1));
        } else {
            display.setText("0");
        }
        operatorClicked = false;
    }

    private void numberClick(String digit) {
        if (operatorClicked) {
            display.setText(digit);
            operatorClicked = false;
        } else {
            String current = display.getText();
            if (current.equals("0")) {
                display.setText(digit);
            } else {
                display.setText(current + digit);
            }
        }
    }

    private void decimalClick() {
        if (operatorClicked) {
            display.setText("0.");
            operatorClicked = false;
        } else {
            String current = display.getText();
            if (!current.contains(".")) {
                display.setText(current + ".");
            }
        }
    }

    private void operatorClick(String op) {
        if (operator != null && !operatorClicked) {
            calculate();
        }
        firstNumber = Double.parseDouble(display.getText());
        operator = op;
        operatorClicked = true;
    }

    private void calculate() {
        try {
            double secondNumber = Double.parseDouble(display.getText());
            double result = 0;

            switch (operator) {
                case "+":
                    result = firstNumber + secondNumber;
                    break;
                case "-":
                    result = firstNumber - secondNumber;
                    break;
                case "*":
                    result = firstNumber * secondNumber;
                    break;
                case "/":
                    if (secondNumber == 0) {
                        JOptionPane.showMessageDialog(this, "Cannot divide by zero!", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    result = firstNumber / secondNumber;
                    break;
            }

            // Format result to avoid unnecessary decimals
            if (result == (long) result) {
                display.setText(String.valueOf((long) result));
            } else {
                display.setText(String.valueOf(result));
            }

            operator = null;
            operatorClicked = true;

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid input!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void negate() {
        try {
            double value = Double.parseDouble(display.getText());
            value = -value;
            if (value == (long) value) {
                display.setText(String.valueOf((long) value));
            } else {
                display.setText(String.valueOf(value));
            }
        } catch (NumberFormatException ex) {
            // Ignore
        }
    }

    private void percentage() {
        try {
            double value = Double.parseDouble(display.getText());
            value = value / 100;
            if (value == (long) value) {
                display.setText(String.valueOf((long) value));
            } else {
                display.setText(String.valueOf(value));
            }
            operatorClicked = false;
        } catch (NumberFormatException ex) {
            // Ignore
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }

            new Calculator().setVisible(true);
        });
    }
}

