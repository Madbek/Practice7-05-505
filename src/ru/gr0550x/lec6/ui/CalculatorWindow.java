package ru.gr0550x.lec6.ui;

import ru.gr0550x.lec6.application.CalculationReportGenerator;
import ru.gr0550x.lec6.application.CalculationService;
import ru.gr0550x.lec6.application.CommandHistory;
import ru.gr0550x.lec6.domain.Calculation;
import ru.gr0550x.lec6.domain.MethodRealisation;
import ru.gr0550x.lec6.domain.MethodRealisations;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class CalculatorWindow extends JFrame implements CalculatorView {
    private final JTextField formulaField = new JTextField(24);
    private final JTextField variableField = new JTextField("x", 8);
    private final JTextField lowerField = new JTextField(8);
    private final JTextField upperField = new JTextField(8);
    private final JTextField intervalsField = new JTextField("100", 8);
    private final JComboBox<MethodRealisation> methodBox = new JComboBox<>(
            MethodRealisations.standard().toArray(new MethodRealisation[0])
    );
    private final JButton calculateButton = new JButton("Вычислить");
    private final JButton deleteButton = new JButton("Удалить");
    private final JButton undoButton = new JButton("Отменить");
    private final DefaultListModel<Calculation> listModel = new DefaultListModel<>();
    private final JList<Calculation> calculationList = new JList<>(listModel);
    private final JButton shortReportButton = new JButton("Краткий отчёт");
    private final JButton detailedReportButton = new JButton("Подробный отчёт");

    private final CommandHistory history;
    private final CalculationFormPresenter formPresenter;
    private final CalculationListPresenter listPresenter;

    public CalculatorWindow(CalculationService service, CommandHistory history,
                            List<CalculationReportGenerator> reportGenerators) {
        this.history = history;
        this.formPresenter = new CalculationFormPresenter(this, service, history);
        this.listPresenter = new CalculationListPresenter(this, service, history, reportGenerators);

        setTitle("Вычисление определённого интеграла");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        buildLayout();
        setMinimumSize(new Dimension(760, 500));
        setSize(850, 560);
        setLocationRelativeTo(null);
        listPresenter.start();
    }

    private void buildLayout() {
        JPanel form = new JPanel(new GridLayout(6, 2, 6, 6));
        form.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));
        form.add(new JLabel("Формула f:") );
        form.add(formulaField);
        form.add(new JLabel("Переменная интегрирования:"));
        form.add(variableField);
        form.add(new JLabel("Нижний предел a:"));
        form.add(lowerField);
        form.add(new JLabel("Верхний предел b:"));
        form.add(upperField);
        form.add(new JLabel("Число отрезков n:"));
        form.add(intervalsField);
        form.add(new JLabel("Метод интегрирования:"));
        form.add(methodBox);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttons.add(calculateButton);
        buttons.add(deleteButton);
        buttons.add(undoButton);

        JPanel reportButtons = new JPanel(new FlowLayout(FlowLayout.CENTER));
        reportButtons.add(shortReportButton);
        reportButtons.add(detailedReportButton);

        JPanel controls = new JPanel(new GridLayout(2, 1));
        controls.add(buttons);
        controls.add(reportButtons);

        JPanel top = new JPanel(new BorderLayout(5, 5));
        top.add(form, BorderLayout.CENTER);
        top.add(controls, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(calculationList), BorderLayout.CENTER);

        calculationList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                          int index, boolean selected, boolean hasFocus) {
                super.getListCellRendererComponent(list, value, index, selected, hasFocus);
                Calculation calculation = (Calculation) value;
                setText("f(" + calculation.getVariable() + ") = " + calculation.getFormula()
                        + " | I = " + String.format(java.util.Locale.ROOT, "%.8f", calculation.getResult()));
                return this;
            }
        });

        calculationList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) updateCommandButtons();
        });
        calculateButton.addActionListener(e -> {
            formPresenter.calculateClicked();
            updateCommandButtons();
        });
        undoButton.addActionListener(e -> {
            formPresenter.undoLast();
            updateCommandButtons();
        });
        deleteButton.addActionListener(e -> {
            listPresenter.deleteSelected();
            updateCommandButtons();
        });
        shortReportButton.addActionListener(e -> listPresenter.showReport(0));
        detailedReportButton.addActionListener(e -> listPresenter.showReport(1));
        updateCommandButtons();
    }

    @Override public String getFormula() { return formulaField.getText(); }
    @Override public String getVariable() { return variableField.getText(); }
    @Override public String getLowerText() { return lowerField.getText(); }
    @Override public String getUpperText() { return upperField.getText(); }
    @Override public String getIntervalsText() { return intervalsField.getText(); }
    @Override public MethodRealisation getMethod() { return (MethodRealisation) methodBox.getSelectedItem(); }
    @Override public Calculation getSelected() { return calculationList.getSelectedValue(); }

    @Override
    public Map<String, Double> requestParameterValues(Set<String> parameterNames) {
        if (parameterNames.isEmpty()) return Map.of();

        JPanel panel = new JPanel(new GridLayout(parameterNames.size(), 2, 8, 8));
        Map<String, JTextField> fields = new LinkedHashMap<>();
        for (String name : parameterNames) {
            panel.add(new JLabel(name + " ="));
            JTextField field = new JTextField("1.0", 12);
            fields.put(name, field);
            panel.add(field);
        }

        int result = JOptionPane.showConfirmDialog(
                this, panel, "Введите значения параметров функции",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );
        if (result != JOptionPane.OK_OPTION) return null;

        Map<String, Double> values = new LinkedHashMap<>();
        for (Map.Entry<String, JTextField> entry : fields.entrySet()) {
            String text = entry.getValue().getText().trim().replace(',', '.');
            try {
                double value = Double.parseDouble(text);
                if (!Double.isFinite(value)) throw new NumberFormatException();
                values.put(entry.getKey(), value);
            } catch (NumberFormatException ex) {
                showError("Для параметра " + entry.getKey() + " введите конечное число");
                return null;
            }
        }
        return values;
    }

    @Override
    public void clearForm() {
        formulaField.setText("");
        lowerField.setText("");
        upperField.setText("");
    }

    @Override
    public void showCalculations(List<Calculation> calculations) {
        listModel.clear();
        for (Calculation calculation : calculations) listModel.addElement(calculation);
        updateCommandButtons();
    }

    @Override
    public void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Ошибка", JOptionPane.ERROR_MESSAGE);
    }

    @Override
    public void showReport(String report) {
        JTextArea textArea = new JTextArea(report, 18, 55);
        textArea.setEditable(false);
        textArea.setCaretPosition(0);
        JOptionPane.showMessageDialog(this, new JScrollPane(textArea),
                "Отчёт о вычислениях", JOptionPane.INFORMATION_MESSAGE);
    }

    private void updateCommandButtons() {
        undoButton.setEnabled(history.canUndo());
        deleteButton.setEnabled(listPresenter.canDeleteSelected());
    }
}
