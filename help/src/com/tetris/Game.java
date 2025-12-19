package com.tetris;

import javax.swing.JFrame;          // Основное окно приложения
import javax.swing.Timer;           // Таймер для периодических событий
import java.awt.event.WindowAdapter; // Адаптер для обработки событий окна
import java.awt.event.WindowEvent;   // События окна (свертывание и т.д.)

public class Game {
    // Основные компоненты игры
    private JFrame frame;            // Главное окно приложения
    private final GamePanel panel;   // Панель отрисовки игрового поля
    private final Board board;       // Логика игрового поля и фигур
    private Timer timer;             // Таймер для обновления игры (падения фигур)
    private Timer timeCounter;       // Таймер для отсчета времени игры
    private final int delay;         // Интервал между падениями фигур (мс)
    private int seconds = 0;         // Счетчик времени игры в секундах
    private final DatabaseManager dbManager; // Менеджер для работы с базой данных
    private int bestScore = 0;       // Лучший счет из базы данных
    private boolean paused = false;  // Флаг паузы (игрок нажал паузу)
    private boolean autoPaused = false; // Флаг автоматической паузы (окно свернуто)
    private GameSpeed speedManager;  // Менеджер скорости игры (ускорение со временем)
    private LineClearEffect lineEffect; // Эффект анимации при очистке линий

    // Конструктор: инициализация всех компонентов игры
    public Game() {
        delay = Constants.INIT_DELAY_MS; // Начальная скорость падения из констант
        dbManager = new DatabaseManager(); // Создаем менеджер БД
        bestScore = dbManager.getBestScore(); // Загружаем лучший счет из БД

        // Создаем игровые объекты
        board = new Board(Constants.ROWS, Constants.COLS); // Игровое поле
        panel = new GamePanel(board, this); // Панель отрисовки
        lineEffect = new LineClearEffect(board); // Эффект очистки линий

        // Настраиваем компоненты
        setupFrame();        // Окно приложения
        setupTimer();        // Таймер игры
        setupTimeCounter();  // Таймер отсчета времени

        speedManager = new GameSpeed(timer); // Менеджер скорости (работает с таймером)
    }

    // Геттер для менеджера скорости
    public GameSpeed getSpeedManager() {
        return speedManager;
    }

    // Геттер для эффекта очистки линий
    public LineClearEffect getLineEffect() {
        return lineEffect;
    }

    // Настройка главного окна приложения
    private void setupFrame() {
        frame = new JFrame("Tetris - Java"); // Создаем окно с заголовком
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // Закрытие = выход
        frame.add(panel);    // Добавляем игровую панель в окно
        frame.pack();        // Автоподгон размера под содержимое
        frame.setResizable(false); // Запрещаем изменение размера
        frame.setLocationRelativeTo(null); // Центрируем окно на экране

        // Слушатель событий окна (свертывание/развертывание)
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowIconified(WindowEvent e) {
                // При свертывании окна - автоматическая пауза
                if (!paused && !panel.isGameOver()) {
                    autoPause();
                }
            }

            @Override
            public void windowDeiconified(WindowEvent e) {
                // При развертывании окна - снятие автоматической паузы
                if (autoPaused && !panel.isGameOver()) {
                    autoResume();
                }
            }
        });
    }

    // Настройка основного таймера игры
    private void setupTimer() {
        // Таймер вызывает update() каждые delay миллисекунд
        timer = new Timer(delay, e -> update());
    }

    // Настройка таймера отсчета времени
    private void setupTimeCounter() {
        // Таймер увеличивает seconds каждую секунду (1000 мс)
        timeCounter = new Timer(1000, e -> {
            if (!paused && !panel.isGameOver()) { // Только если игра активна
                seconds++;
                panel.repaint(); // Обновляем отображение времени
            }
        });
    }

    // Автоматическая пауза при свертывании окна
    private void autoPause() {
        if (!paused && !panel.isGameOver()) {
            paused = true;
            autoPaused = true; // Отмечаем, что это авто-пауза
            panel.setPaused(paused); // Уведомляем панель
            panel.repaint();
        }
    }

    // Автоматическое возобновление при развертывании окна
    private void autoResume() {
        if (autoPaused && !panel.isGameOver()) {
            paused = false;
            autoPaused = false; // Снимаем флаг авто-паузы
            panel.setPaused(paused); // Уведомляем панель
            panel.repaint();
        }
    }

    // Запуск игры
    public void start() {
        frame.setVisible(true);           // Показываем окно
        panel.requestFocusInWindow();     // Фокус на панель для управления
        panel.setupKeyBindings();         // Настройка клавиш управления
        board.spawnNextPiece();           // Создаем первую фигуру
        timer.start();                    // Запускаем игровой таймер
        timeCounter.start();              // Запускаем таймер времени
    }

    // Основной игровой цикл (вызывается таймером)
    private void update() {
        if (paused || panel.isGameOver()) return; // Не обновляем на паузе или после Game Over

        // Шаг 1: Обновляем анимацию очистки линий (если она активна)
        lineEffect.update();

        // Шаг 2: Если анимация завершена и нужно очистить строки
        if (lineEffect.shouldClear()) {
            lineEffect.finish(); // Очищаем строки на поле

            // Шаг 3: После очистки проверяем, нужно ли создавать новую фигуру
            if (!lineEffect.isActive()) {
                // Пытаемся создать новую фигуру
                if (!board.spawnNextPiece()) {
                    // Если нельзя создать (поле переполнено) - конец игры
                    saveGameResult();     // Сохраняем результат
                    panel.setGameOver(true); // Устанавливаем Game Over
                }
            }
        }

        // Шаг 4: Если нет активной анимации - двигаем текущую фигуру
        if (!lineEffect.isActive()) {
            // Пытаемся опустить фигуру
            if (!board.stepDown()) {
                // Если фигура не может опуститься дальше:
                board.lockPiece(); // Фиксируем ее на поле

                // Запускаем проверку на заполненные линии
                lineEffect.startChecking();

                // Если сразу нет линий для очистки - создаем новую фигуру
                if (!lineEffect.isActive()) {
                    if (!board.spawnNextPiece()) {
                        saveGameResult();
                        panel.setGameOver(true);
                    }
                }
            }
        }

        panel.repaint(); // Перерисовываем экран
    }

    // Сохранение результатов игры в базу данных
    private void saveGameResult() {
        int lines = board.getClearedLines(); // Количество очищенных линий
        int score = board.getScore();        // Набранные очки
        int gameTime = seconds;              // Время игры
        dbManager.saveGame(lines, score, gameTime); // Сохраняем в БД

        // Обновляем лучший счет локально
        if (score > bestScore) {
            bestScore = score;
        }
    }

    // Переключение состояния паузы (клавиша P)
    public void togglePause() {
        if (autoPaused) {
            autoPaused = false; // Снимаем авто-паузу если она была
        }

        paused = !paused; // Инвертируем состояние паузы
        panel.setPaused(paused); // Уведомляем панель
    }

    // Перезапуск игры
    public void restart() {
        paused = false;          // Снимаем паузу
        autoPaused = false;      // Снимаем авто-паузу
        seconds = 0;             // Сбрасываем время
        board.reset();           // Сбрасываем игровое поле
        panel.reset();           // Сбрасываем панель
        lineEffect.reset();      // Сбрасываем эффекты
        board.spawnNextPiece();  // Создаем новую фигуру
        panel.repaint();         // Обновляем экран
    }

    // Геттеры для доступа к данным
    public int getElapsedSeconds() {
        return seconds; // Прошедшее время в секундах
    }

    public int getBestScore() {
        return bestScore; // Лучший счет
    }
}