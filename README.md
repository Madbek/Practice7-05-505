# Practice7-05-505

Учебный проект вычисления определённых интегралов на Java Swing.

## Требования

- JDK 17 или новее (проект проверен на JDK 21)
- библиотека `exp4j-0.4.8.jar` находится в каталоге `libs`

## Запуск из IntelliJ IDEA

1. Откройте файл `Practice7-05-505.iml` или каталог проекта.
2. Убедитесь, что `libs/exp4j-0.4.8.jar` добавлена как библиотека проекта.
3. В качестве главного класса выберите `Main` (файл `src/Main.java`).
4. Запустите `Main.main()`.

## Ввод функции

- Формула: например `a*t^2+b*sin(t)`.
- Переменная интегрирования: например `t`.
- Если формула содержит дополнительные имена параметров, приложение автоматически обнаружит их и откроет окно для ввода значений.
- Константы `pi` и `e`, а также стандартные функции exp4j (`sin`, `cos`, `sqrt`, `log` и др.) не запрашиваются как параметры.

Параметры, переменная и формула собираются в `FunctionDefenition` с помощью `FunctionDefenition.Builder` и сохраняются вместе с результатом вычисления.

## Паттерны

- Builder — `domain/FunctionDefenition.java`.
- Decorator — `domain/TimedIntegrationMethod.java`; время выполнения сохраняется в `domain/Calculation.java` и выводится в подробном отчёте.
- Factory Method — `application/CalculationReportGenerator.java`, `ShortCalculationReport.java`, `DetailedCalculationReport.java`.
- Command — `CalculateCommand`, `DeleteCommand`, `CommandHistory`.
- Observer — `CalculationObserver` и `CalculationListPresenter`.
