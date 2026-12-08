package ru.gr0550x.lec6.infrastructure;

import ru.gr0550x.lec6.domain.Calculation;
import ru.gr0550x.lec6.domain.CalculationRepository;

import java.util.ArrayList;
import java.util.List;

public class InMemoryCalculationRepository implements CalculationRepository {
    private final List<Calculation> calculations = new ArrayList<>();

    @Override
    public void save(Calculation calculation) {
        calculations.add(calculation);
    }

    @Override
    public void delete(Calculation calculation) {
        calculations.remove(calculation);
    }

    @Override
    public List<Calculation> findAll() {
        return List.copyOf(calculations);
    }
}