package ru.gr0550x.lec6.domain;

import java.util.function.DoubleUnaryOperator;

public final class Integrator {

    private Integrator() { }                // утилитарный класс: экземпляры не создаём

    public static double integrate(DoubleUnaryOperator f, double a, double b,
                                   int n, MethodRealisation method) {
        if (!(a < b))
            throw new IllegalArgumentException("Нижний предел должен быть меньше верхнего");
        if (n < 1)
            throw new IllegalArgumentException("Число отрезков должно быть не меньше 1");

        var sum = method.method().calculate(f, a, b, n);

        if (!Double.isFinite(sum))
            throw new IllegalArgumentException("Функция не определена или не ограничена на отрезке");
        return sum;
    }
}