package ru.gr0550x.lec6.application;

import ru.gr0550x.lec6.domain.Calculation;

public class DeleteCommand implements Command {
    private final CalculationService service;
    private final Calculation calculation;
    
    public DeleteCommand(CalculationService service, Calculation calculation) {
        this.service = service;
        this.calculation = calculation;
    }
    
    @Override
    public void execute() {
        if (canExecute()) {
            service.delete(calculation);
        }
    }
    
    @Override
    public boolean canExecute() {
        return calculation != null && service.getAll().contains(calculation);
    }
    
    @Override
    public void undo() {
        service.restore(calculation);
    }
}
