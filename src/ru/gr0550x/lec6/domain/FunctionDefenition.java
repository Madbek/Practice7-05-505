package ru.gr0550x.lec6.domain;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

public final class FunctionDefenition {
    private static final Pattern IDENTIFIER = Pattern.compile("[A-Za-z_][A-Za-z0-9_]*");

    private final String formula;
    private final String variable;
    private final Map<String, Double> parameters;

    private FunctionDefenition(Builder builder) {
        this.formula = builder.formula.trim();
        this.variable = builder.variable;
        this.parameters = Collections.unmodifiableMap(new LinkedHashMap<>(builder.parameters));
    }

    public String getFormula() { return formula; }
    public String getVariable() { return variable; }
    public Map<String, Double> getParameters() { return parameters; }

    public static Builder builder(String formula) {
        return new Builder(formula);
    }

    public static class Builder {
        private final String formula;
        private String variable = "x";
        private final Map<String, Double> parameters = new LinkedHashMap<>();

        private Builder(String formula) {
            if (formula == null || formula.isBlank()) {
                throw new IllegalArgumentException("Формула не может быть пустой");
            }
            this.formula = formula.trim();
        }

        public Builder variable(String variable) {
            if (variable == null || !IDENTIFIER.matcher(variable.trim()).matches()) {
                throw new IllegalArgumentException("Имя переменной должно быть идентификатором, например x или t");
            }
            this.variable = variable.trim();
            return this;
        }

        public Builder parameter(String name, double value) {
            if (name == null || !IDENTIFIER.matcher(name.trim()).matches()) {
                throw new IllegalArgumentException("Имя параметра должно быть идентификатором");
            }
            String normalizedName = name.trim();
            if (normalizedName.equals(variable)) {
                throw new IllegalArgumentException("Переменная интегрирования не может быть параметром");
            }
            if (!Double.isFinite(value)) {
                throw new IllegalArgumentException("Значение параметра " + normalizedName + " должно быть конечным числом");
            }
            parameters.put(normalizedName, value);
            return this;
        }

        public FunctionDefenition build() {
            if (parameters.containsKey(variable)) {
                throw new IllegalArgumentException("Переменная не может одновременно быть параметром");
            }
            return new FunctionDefenition(this);
        }
    }
}
