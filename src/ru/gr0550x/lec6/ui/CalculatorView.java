package ru.gr0550x.lec6.ui;

import ru.gr0550x.lec6.domain.Calculation;
import ru.gr0550x.lec6.domain.MethodRealisation;

import java.util.List;
import java.util.Map;
import java.util.Set;
public interface CalculatorView {
    String getFormula();
    String getVariable();
    String getLowerText();
    String getUpperText();
    String getIntervalsText();
    MethodRealisation getMethod();
    Calculation getSelected();

    Map<String, Double> requestParameterValues(Set<String> parameterNames);

    void clearForm();
    void showCalculations(List<Calculation> calculations);
    void showError(String message);
    void showReport(String report);
}
