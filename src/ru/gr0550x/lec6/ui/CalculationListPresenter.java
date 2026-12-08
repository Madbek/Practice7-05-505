package ru.gr0550x.lec6.ui;

import ru.gr0550x.lec6.application.*;
import ru.gr0550x.lec6.domain.Calculation;

import java.util.List;

public class CalculationListPresenter implements CalculationObserver {
    private final CalculatorView view;
    private final CalculationService service;
    private final CommandHistory history;
    private final List<CalculationReportGenerator> reportGenerators;

    public CalculationListPresenter(
            CalculatorView view,
            CalculationService service,
            CommandHistory history,
            List<CalculationReportGenerator> reportGenerators
    ) {
        this.view = view;
        this.service = service;
        this.history = history;
        this.reportGenerators = List.copyOf(reportGenerators);
        service.addFollower(this);
    }

    public void start() { refresh(); }

    public void refresh() {
        view.showCalculations(service.getAll());
    }

    public boolean canDeleteSelected() {
        return new DeleteCommand(service, view.getSelected()).canExecute();
    }

    public void deleteSelected() {
        Calculation calculation = view.getSelected();
        if (calculation == null) {
            view.showError("Выберите расчёт в списке");
            return;
        }
        history.execute(new DeleteCommand(service, calculation));
    }

    @Override
    public void CalculationsChanged() { refresh(); }

    public void showReport(int generatorNum) {
        if (generatorNum < 0 || generatorNum >= reportGenerators.size()) {
            view.showError("Выбран неподдерживаемый тип отчёта");
            return;
        }
        String report = reportGenerators.get(generatorNum).generate(service.getAll());
        view.showReport(report);
    }

}
