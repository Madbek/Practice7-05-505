import ru.gr0550x.lec6.application.CalculationReportGenerator;
import ru.gr0550x.lec6.application.CalculationService;
import ru.gr0550x.lec6.application.CommandHistory;
import ru.gr0550x.lec6.application.DetailedCalculationReport;
import ru.gr0550x.lec6.application.ShortCalculationReport;
import ru.gr0550x.lec6.infrastructure.Exp4jFormulaParser;
import ru.gr0550x.lec6.infrastructure.InMemoryCalculationRepository;
import ru.gr0550x.lec6.ui.CalculatorWindow;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        CalculationService service = new CalculationService(
                new InMemoryCalculationRepository(),
                new Exp4jFormulaParser()
        );

        CommandHistory history = new CommandHistory();
        List<CalculationReportGenerator> reportGenerators = List.of(
                new ShortCalculationReport(),
                new DetailedCalculationReport()
        );

        CalculatorWindow window = new CalculatorWindow(service, history, reportGenerators);
        window.setVisible(true);
    }
}
