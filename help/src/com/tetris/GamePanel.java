package com.tetris;
import javax.swing.JPanel;           // Базовый класс для отрисовки компонентов
import javax.swing.KeyStroke;        // Класс для работы с клавишами клавиатуры
import javax.swing.AbstractAction;   // Базовый класс для действий по нажатию клавиш
import javax.swing.InputMap;         // Карта привязки клавиш к действиям
import javax.swing.ActionMap;        // Карта действий для клавиш
import java.awt.event.ActionEvent;   // Событие действия
import java.awt.Graphics;            // Графический контекст для рисования
import java.awt.Color;               // Цвета для отрисовки
import java.awt.Dimension;          // Размеры компонента
import java.awt.Font;               // Шрифты для текста
import java.awt.event.KeyEvent;     // Константы клавиш клавиатуры
import java.awt.FontMetrics;        // Метрики шрифта для центрирования текста

public class GamePanel extends JPanel {
    // Основные ссылки на игровые объекты
    private Board board;             // Логика игрового поля
    private Game game;               // Основной контроллер игры
    private boolean gameOver = false; // Флаг окончания игры
    private boolean paused = false;  // Флаг паузы

    // Цветовая палитра игры (фиксированные константы)
    private final Color BACKGROUND_COLOR = new Color(20, 20, 30);      // Темно-синий фон
    private final Color GRID_BACKGROUND = new Color(30, 30, 45);       // Фон игрового поля
    private final Color GRID_LINE_COLOR = new Color(50, 50, 70);       // Цвет линий сетки
    private final Color SIDE_PANEL_COLOR = new Color(35, 35, 50);      // Фон боковой панели
    private final Color TEXT_COLOR = new Color(220, 220, 255);         // Цвет основного текста
    private final Color HIGHLIGHT_COLOR = new Color(100, 200, 255);    // Цвет акцентов

    // Конструктор: инициализация панели
    public GamePanel(Board board, Game game) {
        this.board = board;          // Сохраняем ссылку на игровое поле
        this.game = game;            // Сохраняем ссылку на контроллер игры
        // Устанавливаем фиксированный размер из констант
        setPreferredSize(new Dimension(Constants.PANEL_WIDTH, Constants.PANEL_HEIGHT));
        setBackground(BACKGROUND_COLOR); // Устанавливаем цвет фона
    }

    // Настройка привязки клавиш клавиатуры к действиям
    public void setupKeyBindings() {
        // InputMap - связывает клавиши с именами действий
        InputMap im = getInputMap(WHEN_IN_FOCUSED_WINDOW);
        // ActionMap - связывает имена действий с конкретными действиями
        ActionMap am = getActionMap();

        // Привязка клавиш к именам действий
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, 0), "left");      // Стрелка влево
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0), "right");    // Стрелка вправо
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_UP, 0), "rotate");      // Стрелка вверх
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0), "down");      // Стрелка вниз
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), "drop");     // Пробел
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_P, 0), "pause");        // Клавиша P
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_R, 0), "restart");      // Клавиша R
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_S, 0), "speed");        // Клавиша S

        // Привязка имени "left" к действию движения влево
        am.put("left", new AbstractAction(){
            public void actionPerformed(ActionEvent e){
                if(!paused && !gameOver) board.moveLeft(); // Действие только если игра активна
                repaint(); // Перерисовка после действия
            }
        });
        // Привязка имени "right" к действию движения вправо
        am.put("right", new AbstractAction(){
            public void actionPerformed(ActionEvent e){
                if(!paused && !gameOver) board.moveRight();
                repaint();
            }
        });
        // Привязка имени "rotate" к действию поворота фигуры
        am.put("rotate", new AbstractAction(){
            public void actionPerformed(ActionEvent e){
                if(!paused && !gameOver) board.rotate();
                repaint();
            }
        });
        // Привязка имени "down" к ускоренному падению
        am.put("down", new AbstractAction(){
            public void actionPerformed(ActionEvent e){
                if(!paused && !gameOver) board.stepDown();
                repaint();
            }
        });
        // Привязка имени "drop" к моментальному падению
        am.put("drop", new AbstractAction(){
            public void actionPerformed(ActionEvent e){
                if(!paused && !gameOver) board.drop();
                repaint();
            }
        });
        // Привязка имени "pause" к переключению паузы
        am.put("pause", new AbstractAction(){
            public void actionPerformed(ActionEvent e){
                game.togglePause(); // Вызываем метод игры
                repaint();
            }
        });
        // Привязка имени "restart" к перезапуску игры
        am.put("restart", new AbstractAction(){
            public void actionPerformed(ActionEvent e){
                game.restart(); // Вызываем метод игры
                repaint();
            }
        });
        // Привязка имени "speed" к изменению скорости
        am.put("speed", new AbstractAction(){
            public void actionPerformed(ActionEvent e){
                game.getSpeedManager().toggle(); // Переключаем скорость
                repaint();
            }
        });
    }

    // Сеттер для установки состояния паузы
    public void setPaused(boolean v) { paused = v; }

    // Сеттер и геттер для состояния игры
    public void setGameOver(boolean v) { gameOver = v; }
    public boolean isGameOver() { return gameOver; }

    // Сброс состояния панели к начальному
    public void reset() {
        gameOver = false;
        paused = false;
    }

    // Основной метод отрисовки компонента (вызывается автоматически)
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g); // Очистка фона стандартным способом

        drawGameBoard(g);    // Рисуем игровое поле и фиксированные блоки
        drawSidePanel(g);    // Рисуем боковую панель с информацией

        // Если игра не окончена, рисуем текущую фигуру и эффекты
        if (!gameOver) {
            drawCurrentPiece(g); // Рисуем текущую падающую фигуру
            // Рисуем эффект очистки строк (если активен)
            game.getLineEffect().draw(g);
        }

        drawGameStatus(g); // Рисуем статусы (пауза, game over)
    }

    // Отрисовка игрового поля
    private void drawGameBoard(Graphics g) {
        // 1. Рисуем фон игрового поля
        g.setColor(GRID_BACKGROUND);
        g.fillRect(0, 0, Constants.COLS * Constants.BLOCK_SIZE, getHeight());

        // 2. Рисуем сетку поля
        g.setColor(GRID_LINE_COLOR);
        // Вертикальные линии
        for (int i = 0; i <= Constants.COLS; i++) {
            g.drawLine(i * Constants.BLOCK_SIZE, 0,
                    i * Constants.BLOCK_SIZE, getHeight());
        }
        // Горизонтальные линии
        for (int i = 0; i <= Constants.ROWS; i++) {
            g.drawLine(0, i * Constants.BLOCK_SIZE,
                    Constants.COLS * Constants.BLOCK_SIZE, i * Constants.BLOCK_SIZE);
        }

        // 3. Рисуем все зафиксированные блоки
        Color[][] grid = board.getGrid(); // Получаем матрицу цветов
        for (int r = 0; r < grid.length; r++) {
            for (int c = 0; c < grid[0].length; c++) {
                Color col = grid[r][c];
                if (col != null) drawBlock(g, c, r, col); // Если есть блок - рисуем его
            }
        }
    }

    // Отрисовка боковой информационной панели
    private void drawSidePanel(Graphics g) {
        // 1. Рисуем фон боковой панели
        g.setColor(SIDE_PANEL_COLOR);
        g.fillRect(Constants.COLS * Constants.BLOCK_SIZE, 0,
                Constants.SIDE_PANEL_WIDTH, getHeight());

        // 2. Рисуем рамку вокруг панели
        g.setColor(HIGHLIGHT_COLOR);
        g.drawRect(Constants.COLS * Constants.BLOCK_SIZE, 0,
                Constants.SIDE_PANEL_WIDTH - 1, getHeight() - 1);

        // 3. Рисуем информационные тексты
        g.setColor(TEXT_COLOR);
        g.setFont(new Font("Arial", Font.BOLD, 20));

        int y = 40; // Начальная вертикальная позиция
        g.drawString("TETRIS", Constants.INFO_PANEL_X, y); // Заголовок

        y += 50; // Смещаем вниз
        // Время игры
        g.setFont(new Font("Arial", Font.BOLD, 16));
        g.drawString("Time:", Constants.INFO_PANEL_X, y);
        g.setFont(new Font("Arial", Font.PLAIN, 16));
        g.drawString(formatTime(game.getElapsedSeconds()), Constants.INFO_PANEL_X + 70, y);

        y += 30; // Смещаем вниз
        // Количество линий
        g.setFont(new Font("Arial", Font.BOLD, 16));
        g.drawString("Lines:", Constants.INFO_PANEL_X, y);
        g.setFont(new Font("Arial", Font.PLAIN, 16));
        g.drawString(String.valueOf(board.getClearedLines()), Constants.INFO_PANEL_X + 70, y);

        y += 30; // Смещаем вниз
        // Текущий счет
        g.setFont(new Font("Arial", Font.BOLD, 16));
        g.drawString("Score:", Constants.INFO_PANEL_X, y);
        g.setFont(new Font("Arial", Font.PLAIN, 16));
        g.drawString(String.valueOf(board.getScore()), Constants.INFO_PANEL_X + 70, y);

        y += 30; // Смещаем вниз
        // Лучший счет
        g.setFont(new Font("Arial", Font.BOLD, 16));
        g.drawString("Best:", Constants.INFO_PANEL_X, y);
        g.setFont(new Font("Arial", Font.PLAIN, 16));
        g.drawString(String.valueOf(game.getBestScore()), Constants.INFO_PANEL_X + 70, y);

        y += 40; // Смещаем вниз
        // Скорость игры
        g.setFont(new Font("Arial", Font.BOLD, 16));
        g.drawString("Speed:", Constants.INFO_PANEL_X, y);
        g.setFont(new Font("Arial", Font.PLAIN, 16));
        String speedText = game.getSpeedManager().getName(); // Получаем название скорости
        g.drawString(speedText, Constants.INFO_PANEL_X + 70, y);

        y += 20; // Смещаем вниз
        // Подсказка для изменения скорости
        g.setColor(new Color(180, 180, 255));
        g.setFont(new Font("Arial", Font.PLAIN, 10));
        g.drawString("[S] change speed", Constants.INFO_PANEL_X, y);

        y += 40; // Смещаем вниз
        // Заголовок управления
        g.setColor(TEXT_COLOR);
        g.setFont(new Font("Arial", Font.BOLD, 14));
        g.drawString("Controls:", Constants.INFO_PANEL_X, y);

        // Список управляющих клавиш
        g.setFont(new Font("Arial", Font.PLAIN, 12));
        String[] controls = {
                "← → Move",      // Движение
                "↑ Rotate",      // Поворот
                "↓ Speed up",    // Ускорение падения
                "SPACE Drop",    // Моментальное падение
                "P Pause/Resume",// Пауза
                "R Restart",     // Перезапуск
                "S Change speed" // Изменение скорости
        };

        // Рисуем все строки управления
        for (int i = 0; i < controls.length; i++) {
            y += 20; // Смещаем каждую строку вниз
            g.drawString(controls[i], Constants.INFO_PANEL_X, y);
        }
    }

    // Форматирование времени из секунд в "мм:сс"
    private String formatTime(int seconds) {
        int min = seconds / 60;   // Минуты
        int sec = seconds % 60;   // Секунды
        return String.format("%02d:%02d", min, sec); // Форматирование с лидирующими нулями
    }

    // Отрисовка текущей падающей фигуры
    private void drawCurrentPiece(Graphics g) {
        Piece cur = board.getCurrent(); // Получаем текущую фигуру
        if (cur != null) {
            // Проходим по всем блокам фигуры
            for (int r = 0; r < cur.shape.length; r++) {
                for (int c = 0; c < cur.shape[r].length; c++) {
                    if (cur.shape[r][c] != 0) { // Если блок существует
                        int br = board.getCurRow() + r; // Абсолютная строка на поле
                        int bc = board.getCurCol() + c; // Абсолютная колонка на поле
                        if (br >= 0) { // Рисуем только видимые блоки (не над полем)
                            drawBlock(g, bc, br, cur.color); // Рисуем блок
                        }
                    }
                }
            }
        }
    }

    // Отрисовка статусов игры (пауза, game over)
    private void drawGameStatus(Graphics g) {
        // Если игра на паузе
        if (paused) {
            // Полупрозрачное затемнение
            g.setColor(new Color(0, 0, 0, 150)); // Черный с прозрачностью 150/255
            g.fillRect(0, 0, Constants.COLS * Constants.BLOCK_SIZE, getHeight());

            // Текст "PAUSED"
            g.setColor(Color.YELLOW);
            g.setFont(new Font("Arial", Font.BOLD, 36));
            String text = "PAUSED";
            FontMetrics fm = g.getFontMetrics(); // Для центрирования текста
            int x = (Constants.COLS * Constants.BLOCK_SIZE - fm.stringWidth(text)) / 2;
            int y = getHeight() / 2;
            g.drawString(text, x, y);

            // Подсказка продолжения
            g.setFont(new Font("Arial", Font.PLAIN, 14));
            text = "Press P to continue";
            fm = g.getFontMetrics();
            x = (Constants.COLS * Constants.BLOCK_SIZE - fm.stringWidth(text)) / 2;
            g.drawString(text, x, y + 30);
        }

        // Если игра окончена
        if (gameOver) {
            // Полупрозрачное затемнение
            g.setColor(new Color(0, 0, 0, 180)); // Более темное чем при паузе
            g.fillRect(0, 0, Constants.COLS * Constants.BLOCK_SIZE, getHeight());

            // Текст "GAME OVER"
            g.setColor(Color.RED);
            g.setFont(new Font("Arial", Font.BOLD, 36));
            String text = "GAME OVER";
            FontMetrics fm = g.getFontMetrics();
            int x = (Constants.COLS * Constants.BLOCK_SIZE - fm.stringWidth(text)) / 2;
            int y = getHeight() / 2 - 20; // Немного выше центра
            g.drawString(text, x, y);

            // Финальный счет
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.PLAIN, 16));
            text = "Final Score: " + board.getScore();
            fm = g.getFontMetrics();
            x = (Constants.COLS * Constants.BLOCK_SIZE - fm.stringWidth(text)) / 2;
            g.drawString(text, x, y + 30);

            // Лучший счет
            text = "Best Score: " + game.getBestScore();
            fm = g.getFontMetrics();
            x = (Constants.COLS * Constants.BLOCK_SIZE - fm.stringWidth(text)) / 2;
            g.drawString(text, x, y + 55);

            // Подсказка перезапуска
            text = "Press R to restart";
            fm = g.getFontMetrics();
            x = (Constants.COLS * Constants.BLOCK_SIZE - fm.stringWidth(text)) / 2;
            g.drawString(text, x, y + 85);
        }
    }

    // Рисование одного блока с 3D-эффектом
    private void drawBlock(Graphics g, int col, int row, Color color) {
        // Вычисление координат блока
        int x = col * Constants.BLOCK_SIZE;
        int y = row * Constants.BLOCK_SIZE;

        // 1. Основной цвет блока
        g.setColor(color);
        g.fillRect(x + 1, y + 1, Constants.BLOCK_SIZE - 2, Constants.BLOCK_SIZE - 2);

        // 2. Светлые грани (верхняя и левая) для 3D-эффекта
        g.setColor(color.brighter());
        g.drawLine(x, y, x, y + Constants.BLOCK_SIZE - 1); // Левая грань
        g.drawLine(x, y, x + Constants.BLOCK_SIZE - 1, y); // Верхняя грань

        // 3. Темные грани (правая и нижняя) для 3D-эффекта
        g.setColor(color.darker());
        g.drawLine(x + Constants.BLOCK_SIZE - 1, y, x + Constants.BLOCK_SIZE - 1, y + Constants.BLOCK_SIZE - 1); // Правая
        g.drawLine(x, y + Constants.BLOCK_SIZE - 1, x + Constants.BLOCK_SIZE - 1, y + Constants.BLOCK_SIZE - 1); // Нижняя

        // 4. Блик (маленький белый квадратик в углу)
        g.setColor(new Color(255, 255, 255, 50)); // Белый с прозрачностью
        g.fillRect(x + 2, y + 2, Constants.BLOCK_SIZE / 3, Constants.BLOCK_SIZE / 3);
    }
}