
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class expressionEvaluation {
    private int precedence(char op) {
        switch (op) {
            case '+':
            case '-':
                return 1;

            case '*':
            case '/':
                return 2;

            case '^':
            case '~': // Unary minus
            case '#': // Unary plus
                return 3;

            default:
                return -1;
        }
    }

    private boolean isRightAssociative(char op) {
        return op == '^' || op == '~' || op == '#';
    }

    private boolean isOpeningBracket(char ch) {
        return ch == '(' || ch == '{' || ch == '[';
    }

    private boolean isClosingBracket(char ch) {
        return ch == ')' || ch == '}' || ch == ']';
    }

    private boolean isMatchingBracket(char open, char close) {
        return (open == '(' && close == ')') ||
                (open == '{' && close == '}') ||
                (open == '[' && close == ']');
    }

    private boolean isOperator(char ch) {
        return ch == '+' || ch == '-' ||
                ch == '*' || ch == '/' || ch == '^';
    }

    private void evaluateTop(
            Deque<Double> numbers,
            char op) {
        if (op == '~' || op == '#') {

            if (numbers.isEmpty()) {
                throw new IllegalArgumentException(
                        "Invalid expression."
                );
            }

            double a = numbers.pop();

            if (op == '~') {
                numbers.push(-a);
            } else {
                numbers.push(a);
            }

            return;
        }

        if (numbers.size() < 2) {
            throw new IllegalArgumentException(
                    "Invalid expression."
            );
        }

        double b = numbers.pop();
        double a = numbers.pop();

        switch (op) {

            case '+':
                numbers.push(a + b);
                break;

            case '-':
                numbers.push(a - b);
                break;

            case '*':
                numbers.push(a * b);
                break;

            case '/':
                if (b == 0.0) {
                    throw new ArithmeticException(
                            "Division by zero."
                    );
                }
                numbers.push(a / b);
                break;

            case '^':
                numbers.push(Math.pow(a, b));
                break;

            default:
                throw new IllegalArgumentException(
                        "Unknown operator: " + op
                );
        }
    }
    public String infixToPostfix(String expression) {

        List<String> output = new ArrayList<>();
        Deque<Character> operators = new ArrayDeque<>();

        char[] chars = expression.toCharArray();

        boolean expectOperand = true;

        for (int i = 0; i < chars.length; i++) {

            char c = chars[i];

            if (Character.isWhitespace(c)) {
                continue;
            }

            if (Character.isDigit(c) || c == '.') {

                if (!expectOperand) {
                    throw new IllegalArgumentException(
                            "Missing operator between operands."
                    );
                }

                StringBuilder sb = new StringBuilder();

                int decimalCount = 0;

                while (i < chars.length &&
                        (Character.isDigit(chars[i]) ||
                                chars[i] == '.')) {

                    if (chars[i] == '.') {
                        decimalCount++;
                    }

                    if (decimalCount > 1) {
                        throw new IllegalArgumentException(
                                "Invalid decimal number."
                        );
                    }

                    sb.append(chars[i]);
                    i++;
                }

                i--;

                String number = sb.toString();

                if (number.equals(".")) {
                    throw new IllegalArgumentException(
                            "Invalid number."
                    );
                }

                Double.parseDouble(number);

                output.add(number);
                expectOperand = false;
            }

            else if (isOpeningBracket(c)) {

                if (!expectOperand) {
                    throw new IllegalArgumentException(
                            "Missing operator before bracket."
                    );
                }

                operators.push(c);
                expectOperand = true;
            }

            else if (isClosingBracket(c)) {

                if (expectOperand) {
                    throw new IllegalArgumentException(
                            "Missing operand."
                    );
                }

                while (!operators.isEmpty() &&
                        !isOpeningBracket(operators.peek())) {

                    output.add(
                            String.valueOf(operators.pop())
                    );
                }

                if (operators.isEmpty() ||
                        !isMatchingBracket(operators.peek(), c)) {

                    throw new IllegalArgumentException(
                            "Mismatched brackets."
                    );
                }

                operators.pop();
                expectOperand = false;
            }

            else if (isOperator(c)) {

                char op = c;

                if (expectOperand) {

                    if (op == '-') {
                        op = '~';
                    }
                    else if (op == '+') {
                        op = '#';
                    }
                    else {
                        throw new IllegalArgumentException(
                                "Invalid operator position."
                        );
                    }

                    operators.push(op);
                    continue;
                }

                while (!operators.isEmpty() &&
                        !isOpeningBracket(operators.peek())) {

                    char top = operators.peek();

                    int currentPrec = precedence(op);
                    int topPrec = precedence(top);

                    if (topPrec > currentPrec ||
                            (topPrec == currentPrec &&
                                    !isRightAssociative(op))) {

                        output.add(
                                String.valueOf(operators.pop())
                        );
                    } else {
                        break;
                    }
                }

                operators.push(op);
                expectOperand = true;
            }

            else {
                throw new IllegalArgumentException(
                        "Invalid character: " + c
                );
            }
        }

        if (expectOperand) {
            throw new IllegalArgumentException(
                    "Incomplete expression."
            );
        }

        while (!operators.isEmpty()) {

            char op = operators.pop();

            if (isOpeningBracket(op)) {
                throw new IllegalArgumentException(
                        "Mismatched brackets."
                );
            }

            output.add(String.valueOf(op));
        }

        return String.join(" ", output);
    }

    public double evaluatePostfix(String postfix) {

        Deque<Double> numbers = new ArrayDeque<>();

        String[] tokens = postfix.trim().split("\\s+");

        for (String token : tokens) {

            if (token.isEmpty()) {
                continue;
            }

            if (token.length() == 1 &&
                    (isOperator(token.charAt(0)) ||
                            token.equals("~") ||
                            token.equals("#"))) {

                evaluateTop(numbers, token.charAt(0));
            }

            else {
                numbers.push(Double.parseDouble(token));
            }
        }

        if (numbers.size() != 1) {
            throw new IllegalArgumentException(
                    "Invalid postfix expression."
            );
        }

        return numbers.pop();
    }

    public double evaluateUsingTwoStacks(String expression) {

        Deque<Double> numbers = new ArrayDeque<>();
        Deque<Character> operators = new ArrayDeque<>();

        char[] chars = expression.toCharArray();

        boolean expectOperand = true;

        for (int i = 0; i < chars.length; i++) {

            char c = chars[i];

            if (Character.isWhitespace(c)) {
                continue;
            }

            if (Character.isDigit(c) || c == '.') {

                if (!expectOperand) {
                    throw new IllegalArgumentException(
                            "Missing operator between operands."
                    );
                }

                StringBuilder sb = new StringBuilder();

                int decimalCount = 0;

                while (i < chars.length &&
                        (Character.isDigit(chars[i]) ||
                                chars[i] == '.')) {

                    if (chars[i] == '.') {
                        decimalCount++;
                    }

                    if (decimalCount > 1) {
                        throw new IllegalArgumentException(
                                "Invalid decimal number."
                        );
                    }

                    sb.append(chars[i]);
                    i++;
                }

                i--;

                if (sb.toString().equals(".")) {
                    throw new IllegalArgumentException(
                            "Invalid number."
                    );
                }

                numbers.push(
                        Double.parseDouble(sb.toString())
                );

                expectOperand = false;
            }

            else if (isOpeningBracket(c)) {

                if (!expectOperand) {
                    throw new IllegalArgumentException(
                            "Missing operator before bracket."
                    );
                }

                operators.push(c);
                expectOperand = true;
            }

            else if (isClosingBracket(c)) {

                if (expectOperand) {
                    throw new IllegalArgumentException(
                            "Missing operand."
                    );
                }

                while (!operators.isEmpty() &&
                        !isOpeningBracket(operators.peek())) {

                    evaluateTop(numbers, operators.pop());
                }

                if (operators.isEmpty() ||
                        !isMatchingBracket(operators.peek(), c)) {

                    throw new IllegalArgumentException(
                            "Mismatched brackets."
                    );
                }

                operators.pop();
                expectOperand = false;
            }

            else if (isOperator(c)) {

                char op = c;

                if (expectOperand) {

                    if (op == '-') {
                        op = '~';
                    }
                    else if (op == '+') {
                        op = '#';
                    }
                    else {
                        throw new IllegalArgumentException(
                                "Invalid operator position."
                        );
                    }

                    operators.push(op);
                    continue;
                }

                while (!operators.isEmpty() &&
                        !isOpeningBracket(operators.peek())) {

                    char top = operators.peek();

                    int currentPrec = precedence(op);
                    int topPrec = precedence(top);

                    if (topPrec > currentPrec ||
                            (topPrec == currentPrec &&
                                    !isRightAssociative(op))) {

                        evaluateTop(numbers, operators.pop());
                    } else {
                        break;
                    }
                }

                operators.push(op);
                expectOperand = true;
            }

            else {
                throw new IllegalArgumentException(
                        "Invalid character: " + c
                );
            }
        }

        if (expectOperand) {
            throw new IllegalArgumentException(
                    "Incomplete expression."
            );
        }

         while (!operators.isEmpty()) {

            char op = operators.pop();

            if (isOpeningBracket(op)) {
                throw new IllegalArgumentException(
                        "Mismatched brackets."
                );
            }

            evaluateTop(numbers, op);
        }

        if (numbers.size() != 1) {
            throw new IllegalArgumentException(
                    "Invalid expression."
            );
        }

        return numbers.pop();
    }

    public double evaluateInfix(String expression) {

        String postfix = infixToPostfix(expression);

        return evaluatePostfix(postfix);
    }
}
