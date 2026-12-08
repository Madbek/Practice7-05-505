package ru.gr0550x.lec6.application;

import ru.gr0550x.lec6.domain.Calculation;

public class ShortCalculationReport extends CalculationReportGenerator {
    @Override
    protected CalculationFormatter createFormatter() {
        return calculation -> "- f(" + calculation.getVariable() + ") = " + calculation.getFormula()
                + " | результат: " + calculation.getResult();
    }
}
