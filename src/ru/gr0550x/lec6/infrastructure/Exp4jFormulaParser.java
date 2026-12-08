package ru.gr0550x.lec6.infrastructure;

import net.objecthunter.exp4j.Expression;
import net.objecthunter.exp4j.ExpressionBuilder;
import ru.gr0550x.lec6.domain.FormulaParser;
import ru.gr0550x.lec6.domain.FunctionDefenition;

import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.function.DoubleUnaryOperator;


public class Exp4jFormulaParser implements FormulaParser {
    private static final Pattern IDENTIFIER = Pattern.compile("[A-Za-z_][A-Za-z0-9_]*");
    private static final Set<String> FUNCTIONS = Set.of(
            "abs", "acos", "asin", "atan", "cbrt", "ceil", "cos", "cosh",
            "floor", "log", "log10", "log2", "sin", "sinh", "sqrt",
            "tan", "tanh", "signum", "exp"
    );
    private static final Set<String> CONSTANTS = Set.of("pi", "e");

    @Override
    public Set<String> findParameters(String formula, String variable) {
        if (formula == null || formula.isBlank()) {
            throw new IllegalArgumentException("Введите формулу");
        }
        if (variable == null || variable.isBlank()) {
            throw new IllegalArgumentException("Введите переменную интегрирования");
        }

        Set<String> parameters = new LinkedHashSet<>();
        Matcher matcher = IDENTIFIER.matcher(formula);
        while (matcher.find()) {
            String name = matcher.group();
            int next = matcher.end();
            while (next < formula.length() && Character.isWhitespace(formula.charAt(next))) {
                next++;
            }
            boolean functionCall = next < formula.length() && formula.charAt(next) == '(';
            if (!name.equals(variable.trim())
                    && !CONSTANTS.contains(name.toLowerCase(Locale.ROOT))
                    && !(functionCall && FUNCTIONS.contains(name.toLowerCase(Locale.ROOT)))) {
                parameters.add(name);
            }
        }
        return parameters;
    }

    @Override
    public DoubleUnaryOperator parse(FunctionDefenition definition) {
        if (definition == null) {
            throw new IllegalArgumentException("Описание функции не задано");
        }
        Expression expression = buildExpression(definition);
        String variable = definition.getVariable();
        return value -> evaluateAt(expression, variable, value);
    }

    private Expression buildExpression(FunctionDefenition definition) {
        try {
            ExpressionBuilder builder = new ExpressionBuilder(definition.getFormula());
            builder.variable(definition.getVariable());
            if (!definition.getParameters().isEmpty()) {
                builder.variables(definition.getParameters().keySet());
            }
            Expression expression = builder.build();
            expression.setVariables(definition.getParameters());
            return expression;
        } catch (RuntimeException ex) {
            throw new IllegalArgumentException("Не удалось разобрать формулу: " + ex.getMessage(), ex);
        }
    }

    private double evaluateAt(Expression expression, String variable, double value) {
        try {
            double result = expression.setVariable(variable, value).evaluate();
            if (!Double.isFinite(result)) {
                throw new IllegalArgumentException("Формула вернула не конечное число");
            }
            return result;
        } catch (RuntimeException ex) {
            throw new IllegalArgumentException(
                    "Не удалось вычислить формулу в точке " + variable + " = " + value + ": " + ex.getMessage(), ex
            );
        }
    }
}
