package ru.gr0550x.lec6.domain;

import java.util.Set;
import java.util.function.DoubleUnaryOperator;


public interface FormulaParser {
    DoubleUnaryOperator parse(FunctionDefenition definition);


    Set<String> findParameters(String formula, String variable);

    default DoubleUnaryOperator parse(String formula) {
        return parse(FunctionDefenition.builder(formula).build());
    }
}
