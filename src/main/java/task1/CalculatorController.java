package task1;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyEvent;

import java.math.BigDecimal;
import java.math.MathContext;

// контроллер калькулятора: логика вычислений и обработка ввода
public class CalculatorController {

    @FXML
    private TextField display;

    // текущий ввод пользователя
    private final StringBuilder input = new StringBuilder();
    // накопленный результат предыдущих операций
    private double accumulator = 0;
    // отложенный оператор, ждущий второй операнд
    private String pendingOperator = null;
    // флаг: следующий ввод начинает новое число
    private boolean startNewNumber = true;
    // флаг: была ошибка
    private boolean errorState = false;

    @FXML
    private void initialize() {
        display.setText("0");
    }

    // обработчик нажатия экранной кнопки
    @FXML
    private void onButtonClick(ActionEvent event) {
        Button btn = (Button) event.getSource();
        handleKey(btn.getText());
    }

    // обработчик клавиатуры, вызывается из CalculatorApp на уровне сцены
    public void onKeyPressed(KeyEvent event) {
        switch (event.getCode()) {
            case ENTER -> { handleKey("="); event.consume(); return; }
            case BACK_SPACE -> { handleKey("⌫"); event.consume(); return; }
            case ESCAPE, DELETE -> { handleKey("C"); event.consume(); return; }
            case NUMPAD0 -> { handleKey("0"); event.consume(); return; }
            case NUMPAD1 -> { handleKey("1"); event.consume(); return; }
            case NUMPAD2 -> { handleKey("2"); event.consume(); return; }
            case NUMPAD3 -> { handleKey("3"); event.consume(); return; }
            case NUMPAD4 -> { handleKey("4"); event.consume(); return; }
            case NUMPAD5 -> { handleKey("5"); event.consume(); return; }
            case NUMPAD6 -> { handleKey("6"); event.consume(); return; }
            case NUMPAD7 -> { handleKey("7"); event.consume(); return; }
            case NUMPAD8 -> { handleKey("8"); event.consume(); return; }
            case NUMPAD9 -> { handleKey("9"); event.consume(); return; }
            case DECIMAL -> { handleKey("."); event.consume(); return; }
            case ADD -> { handleKey("+"); event.consume(); return; }
            case SUBTRACT, MINUS -> { handleKey("-"); event.consume(); return; }
            case MULTIPLY -> { handleKey("*"); event.consume(); return; }
            case DIVIDE, SLASH -> { handleKey("/"); event.consume(); return; }
            default -> { }
        }
        // для остальных клавиш берём введённый символ
        String text = event.getText();
        if (text != null && !text.isEmpty()) {
            if (handleKey(text)) {
                event.consume();
            }
        }
    }

    // единая точка обработки ввода из кнопок и с клавиатуры
    private boolean handleKey(String key) {
        return switch (key) {
            case "0","1","2","3","4","5","6","7","8","9" -> { handleDigit(key); yield true; }
            case ".", "," -> { handleDecimalPoint(); yield true; }
            case "+","-","*","/" -> { handleOperator(key); yield true; }
            case "=" -> { handleEquals(); yield true; }
            case "C" -> { handleClear(); yield true; }
            case "±" -> { handleNegate(); yield true; }
            case "⌫" -> { handleBackspace(); yield true; }
            default -> false;
        };
    }

    // ввод цифры
    private void handleDigit(String digit) {
        if (errorState) {
            resetState();
        }
        if (startNewNumber) {
            input.setLength(0);
            startNewNumber = false;
        }
        // убираем ведущий ноль: 0 -> 5, но 0 остаётся 0
        if (input.length() == 1 && input.charAt(0) == '0') {
            input.setLength(0);
        } else if (input.length() == 2 && input.charAt(0) == '-' && input.charAt(1) == '0') {
            input.setLength(1);
        }
        // ограничение длины числа
        if (input.length() >= 15) {
            return;
        }
        input.append(digit);
        updateDisplay();
    }

    // ввод десятичной точки
    private void handleDecimalPoint() {
        if (errorState) {
            resetState();
        }
        if (startNewNumber) {
            input.setLength(0);
            input.append("0");
            startNewNumber = false;
        } else if (input.length() == 0 || input.toString().equals("-")) {
            input.append("0");
        }
        // вторая точка запрещена
        if (input.indexOf(".") >= 0) {
            return;
        }
        input.append('.');
        updateDisplay();
    }

    // ввод оператора
    private void handleOperator(String op) {
        if (errorState) {
            return;
        }
        if (input.length() == 0 || input.toString().equals("-")) {
            // нет второго операнда
            if (pendingOperator != null) {
                // оператор нажат повторно — заменяем
                pendingOperator = op;
                return;
            }
            // в самом начале разрешаем унарный минус
            if (op.equals("-") && input.length() == 0) {
                input.append("-");
                startNewNumber = false;
                updateDisplay();
            }
            return;
        }
        double value = parseInput();
        try {
            if (pendingOperator != null) {
                accumulator = apply(accumulator, pendingOperator, value);
            } else {
                accumulator = value;
            }
        } catch (ArithmeticException e) {
            showError();
            return;
        }
        pendingOperator = op;
        startNewNumber = true;
        input.setLength(0);
        display.setText(format(accumulator));
    }

    // нажатие равно
    private void handleEquals() {
        if (errorState) {
            return;
        }
        if (pendingOperator == null) {
            // фиксируем введённое число
            if (input.length() > 0 && !input.toString().equals("-")) {
                accumulator = parseInput();
                input.setLength(0);
                startNewNumber = true;
                display.setText(format(accumulator));
            }
            return;
        }
        if (input.length() == 0 || input.toString().equals("-")) {
            // нет второго операнда — ничего не делаем
            return;
        }
        double value = parseInput();
        try {
            accumulator = apply(accumulator, pendingOperator, value);
        } catch (ArithmeticException e) {
            showError();
            return;
        }
        pendingOperator = null;
        input.setLength(0);
        startNewNumber = true;
        display.setText(format(accumulator));
    }

    // сброс всего состояния
    private void handleClear() {
        resetState();
        display.setText("0");
    }

    // смена знака числа
    private void handleNegate() {
        if (errorState) {
            return;
        }
        if (startNewNumber) {
            // начинаем новое отрицательное число
            input.setLength(0);
            input.append("-");
            startNewNumber = false;
            updateDisplay();
            return;
        }
        if (input.length() == 0) {
            input.append("-");
            updateDisplay();
            return;
        }
        if (input.charAt(0) == '-') {
            input.deleteCharAt(0);
        } else {
            input.insert(0, '-');
        }
        if (input.length() == 0) {
            display.setText("0");
        } else {
            updateDisplay();
        }
    }

    // удаление последнего символа
    private void handleBackspace() {
        if (errorState) {
            return;
        }
        if (startNewNumber || input.length() == 0) {
            return;
        }
        input.deleteCharAt(input.length() - 1);
        if (input.length() == 0) {
            display.setText("0");
        } else {
            updateDisplay();
        }
    }

    private void resetState() {
        input.setLength(0);
        accumulator = 0;
        pendingOperator = null;
        startNewNumber = true;
        errorState = false;
    }

    private void updateDisplay() {
        if (input.length() == 0) {
            display.setText("0");
        } else {
            display.setText(input.toString());
        }
    }

    // преобразование текущего ввода в число
    private double parseInput() {
        String s = input.toString();
        if (s.isEmpty() || s.equals("-")) {
            return 0;
        }
        return Double.parseDouble(s);
    }

    // применение оператора к двум числам
    private double apply(double a, String op, double b) {
        return switch (op) {
            case "+" -> a + b;
            case "-" -> a - b;
            case "*" -> a * b;
            case "/" -> {
                // деление на ноль запрещено
                if (b == 0) {
                    throw new ArithmeticException("деление на ноль");
                }
                yield a / b;
            }
            default -> b;
        };
    }

    // показ ошибки и сброс незавершённой операции
    private void showError() {
        errorState = true;
        pendingOperator = null;
        accumulator = 0;
        input.setLength(0);
        startNewNumber = true;
        display.setText("Ошибка: деление на ноль");
    }

    // вывод числа, без лишних хвостов
    private String format(double value) {
        if (value == (long) value && Math.abs(value) < 1e15) {
            return String.valueOf((long) value);
        }
        return BigDecimal.valueOf(value)
                .round(new MathContext(12))
                .stripTrailingZeros()
                .toPlainString();
    }
}
