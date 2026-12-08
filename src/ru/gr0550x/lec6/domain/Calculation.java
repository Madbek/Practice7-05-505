package ru.gr0550x.lec6.domain;

import java.util.Map;


public class Calculation {
    private final FunctionDefenition function;
    private final double lower;
    private final double upper;
    private final int intervals;
    private final String method;
    private final double result;
    private final long elapsedNanoTime;

    public Calculation(FunctionDefenition function, double lower, double upper,
                       int intervals, MethodRealisation method, double result, long elapsedNanoTime) {
        if (function == null) throw new IllegalArgumentException("Описание функции обязательно");
        if (method == null) throw new IllegalArgumentException("Метод интегрирования обязателен");
        this.function = function;
        this.lower = lower;
        this.upper = upper;
        this.intervals = intervals;
        this.method = method.name();
        this.result = result;
        this.elapsedNanoTime = elapsedNanoTime;
    }

    public FunctionDefenition getFunction() { return function; }
    public String getFormula() { return function.getFormula(); }
    public String getVariable() { return function.getVariable(); }
    public Map<String, Double> getParameters() { return function.getParameters(); }
    public double getLower() { return lower; }
    public double getUpper() { return upper; }
    public int getIntervals() { return intervals; }
    public String getMethod() { return method; }
    public double getResult() { return result; }
    public long getElapsedNanoTime() { return elapsedNanoTime; }

    @Override
    public String toString() {
        return "f(" + getVariable() + ") = " + getFormula() + " | I = " + result;
    }
}
