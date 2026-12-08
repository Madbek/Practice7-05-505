package ru.gr0550x.lec6.domain;

import java.util.function.DoubleUnaryOperator;


public class TimedIntegrationMethod implements IntegrationMethod {
    private final IntegrationMethod inner;
    private long elapsed;

    public TimedIntegrationMethod(IntegrationMethod inner) {
        if (inner == null) throw new IllegalArgumentException("Внутренний метод интегрирования обязателен");
        this.inner = inner;
    }

    @Override
    public double calculate(DoubleUnaryOperator function, double a, double b, int n) {
        long start = System.nanoTime();
        try {
            return inner.calculate(function, a, b, n);
        } finally {
            elapsed = System.nanoTime() - start;
        }
    }

    public long getElapsed() { return elapsed; }
}
