package ru.gr0550x.lec6.application;

import ru.gr0550x.lec6.domain.Calculation;

import java.util.Locale;
import java.util.stream.Collectors;

public class DetailedCalculationReport extends CalculationReportGenerator {
    @Override
    protected CalculationFormatter createFormatter() {
        return calculation -> {
            double elapsedMillis = calculation.getElapsedNanoTime() / 1_000_000.0;
            String parameters = calculation.getParameters().isEmpty()
                    ? "нет"
                    : calculation.getParameters().entrySet().stream()
                        .map(entry -> entry.getKey() + " = " + entry.getValue())
                        .collect(Collectors.joining(", "));
            return "- Формула: " + calculation.getFormula()
                    + "\n  Переменная: " + calculation.getVariable()
                    + "\n  Параметры: " + parameters
                    + "\n  Нижний предел: " + calculation.getLower()
                    + "\n  Верхний предел: " + calculation.getUpper()
                    + "\n  Число отрезков: " + calculation.getIntervals()
                    + "\n  Метод: " + calculation.getMethod()
                    + "\n  Результат: " + calculation.getResult()
                    + "\n  Время вычисления: " + String.format(Locale.ROOT, "%.6f мс", elapsedMillis) + "\n";
        };
    }
}
