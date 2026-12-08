package ru.gr0550x.lec6.application;

import ru.gr0550x.lec6.domain.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.DoubleUnaryOperator;

public class CalculationService {
    private final CalculationRepository repository;
    private final FormulaParser parser;
    private final List<CalculationObserver> followers = new ArrayList<>();

    public CalculationService(CalculationRepository repository, FormulaParser parser) {
        this.repository = repository;
        this.parser = parser;
    }

    public Set<String> findParameters(String formula, String variable) {
        return parser.findParameters(formula, variable);
    }

    public Calculation calculate(FunctionDefenition definition, double lower, double upper,
                                  int intervals, MethodRealisation method) {
        DoubleUnaryOperator function = parser.parse(definition);

        TimedIntegrationMethod timedMethod = new TimedIntegrationMethod(method.method());
        MethodRealisation timedRealisation = new MethodRealisation(method.name(), timedMethod);
        double result = Integrator.integrate(function, lower, upper, intervals, timedRealisation);

        Calculation calculation = new Calculation(
                definition, lower, upper, intervals, method, result, timedMethod.getElapsed()
        );
        repository.save(calculation);
        notifyFollowers();
        return calculation;
    }

    public void delete(Calculation calculation) {
        repository.delete(calculation);
        notifyFollowers();
    }

    public List<Calculation> getAll() { return repository.findAll(); }

    public void addFollower(CalculationObserver follower) { followers.add(follower); }
    public void removeFollower(CalculationObserver follower) { followers.remove(follower); }

    private void notifyFollowers() {
        for (CalculationObserver follower : List.copyOf(followers)) {
            follower.CalculationsChanged();
        }
    }

    public void restore(Calculation calculation) {
        repository.save(calculation);
        notifyFollowers();
    }
}
