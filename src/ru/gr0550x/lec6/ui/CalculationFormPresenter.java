package ru.gr0550x.lec6.ui;

import ru.gr0550x.lec6.application.CalculateCommand;
import ru.gr0550x.lec6.application.CalculationService;
import ru.gr0550x.lec6.application.CommandHistory;
import ru.gr0550x.lec6.domain.FunctionDefenition;

import java.util.Map;
import java.util.Set;

public class CalculationFormPresenter {
    private final CalculatorView view;
    private final CalculationService service;
    private final CommandHistory history;

    public CalculationFormPresenter(CalculatorView view, CalculationService service, CommandHistory history) {
        this.view = view;
        this.service = service;
        this.history = history;
    }

    public boolean calculateClicked() {
        try {
            String formula = view.getFormula().trim();
            String variable = view.getVariable().trim();
            if (formula.isEmpty()) throw new IllegalArgumentException("Введите формулу, например sin(x)");
            if (variable.isEmpty()) throw new IllegalArgumentException("Введите имя переменной, например x или t");

            double lower = parseNumber(view.getLowerText(), "Нижний предел");
            double upper = parseNumber(view.getUpperText(), "Верхний предел");
            int intervals = parseInteger(view.getIntervalsText(), "Число отрезков");
            if (lower >= upper) throw new IllegalArgumentException("Нижний предел должен быть меньше верхнего");
            if (intervals < 1) throw new IllegalArgumentException("Число отрезков должно быть положительным");


            Set<String> parameterNames = service.findParameters(formula, variable);
            Map<String, Double> parameterValues = view.requestParameterValues(parameterNames);
            if (parameterValues == null) return false;

            FunctionDefenition.Builder builder = FunctionDefenition.builder(formula)
                    .variable(variable);
            for (String parameterName : parameterNames) {
                Double value = parameterValues.get(parameterName);
                if (value == null) {
                    throw new IllegalArgumentException("Не задано значение параметра " + parameterName);
                }
                builder.parameter(parameterName, value);
            }
            FunctionDefenition definition = builder.build();

            history.execute(new CalculateCommand(
                    service, definition, lower, upper, intervals, view.getMethod()
            ));
            view.clearForm();
            return true;
        } catch (IllegalArgumentException ex) {
            view.showError(ex.getMessage());
            return false;
        }
    }

    public boolean canUndo() { return history.canUndo(); }

    public void undoLast() {
        if (!history.undo()) view.showError("Отменять нечего");
    }

    private double parseNumber(String text, String fieldName) {
        if (text == null || text.isBlank()) throw new IllegalArgumentException(fieldName + " не может быть пустым");
        try {
            double value = Double.parseDouble(text.trim().replace(',', '.'));
            if (!Double.isFinite(value)) throw new NumberFormatException();
            return value;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(fieldName + ": введите конечное число");
        }
    }

    private int parseInteger(String text, String fieldName) {
        if (text == null || text.isBlank()) throw new IllegalArgumentException(fieldName + " не может быть пустым");
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(fieldName + ": введите целое число");
        }
    }
}
