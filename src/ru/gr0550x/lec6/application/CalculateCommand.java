package ru.gr0550x.lec6.application;

import ru.gr0550x.lec6.domain.Calculation;
import ru.gr0550x.lec6.domain.FunctionDefenition;
import ru.gr0550x.lec6.domain.MethodRealisation;

public class CalculateCommand implements Command {
    private final CalculationService service;
    private final FunctionDefenition function;
    private final double lower;
    private final double upper;
    private final int intervals;
    private final MethodRealisation method;
    private Calculation calculation;

    public CalculateCommand(CalculationService service, FunctionDefenition function,
                            double lower, double upper, int intervals, MethodRealisation method) {
        this.service = service;
        this.function = function;
        this.lower = lower;
        this.upper = upper;
        this.intervals = intervals;
        this.method = method;
    }

    @Override
    public boolean canExecute() {
        return function != null && lower < upper && intervals > 0 && method != null;
    }

    @Override
    public void execute() {
        if (!canExecute()) throw new IllegalArgumentException("Проверьте параметры вычисления");
        calculation = service.calculate(function, lower, upper, intervals, method);
    }

    @Override
    public void undo() {
        if (calculation != null) service.delete(calculation);
    }
}
