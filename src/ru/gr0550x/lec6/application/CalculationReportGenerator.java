package ru.gr0550x.lec6.application;

import ru.gr0550x.lec6.domain.Calculation;
import java.util.List;

public abstract class CalculationReportGenerator {
    protected interface CalculationFormatter {
        String format(Calculation calculation);
    }

    protected abstract CalculationFormatter createFormatter();

    public String generate(List<Calculation> calculations) {
        CalculationFormatter formatter = createFormatter();
        StringBuilder report = new StringBuilder("Отчёт о вычислениях интегралов\n\n");

        for (Calculation calculation : calculations) {
            report.append(formatter.format(calculation)).append('\n');
        }

        report.append("\nВсего вычислений: ").append(calculations.size());
        return report.toString();
    }
}
