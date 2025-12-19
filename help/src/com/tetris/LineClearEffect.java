package com.tetris;
import java.awt.Graphics;    // Для рисования анимации
import java.awt.Color;       // Для цветов анимации
import java.util.ArrayList;  // Для хранения строк, которые нужно очистить
import java.util.List;       // Интерфейс List

public class LineClearEffect {
    // Основные поля класса
    private Board board;                     // Ссылка на игровое поле для доступа к данным
    private List<Integer> rowsToClear = new ArrayList<>(); // Список строк, которые нужно очистить
    private long flashStart;                 // Время начала мигания (в миллисекундах)
    private boolean clearing = false;        // Флаг, что идет процесс очистки
    private boolean shouldClear = false;     // Флаг, что пора выполнить фактическое удаление строк

    // Конструктор: принимает игровое поле
    public LineClearEffect(Board board) {
        this.board = board;
    }

    // Обновление анимации (вызывается каждый кадр игры)
    public void update() {
        if (rowsToClear.isEmpty()) return; // Если нет строк для очистки - ничего не делаем

        // Вычисляем, сколько времени прошло с начала мигания
        long time = System.currentTimeMillis() - flashStart;

        // Первые 500 мс - мигание, потом можно очищать
        if (time < 500) {
            shouldClear = false; // Еще мигаем, не очищаем
        } else {
            shouldClear = true;  // Пора очищать все строки (мигание закончилось)
        }
    }

    // Запуск проверки на полные строки
    public void startChecking() {
        rowsToClear.clear(); // Очищаем предыдущий список

        // Ищем ВСЕ полные строки на поле
        for (int row = 0; row < board.getRows(); row++) {
            boolean full = true; // Предполагаем, что строка полная

            // Проверяем каждую ячейку в строке
            for (int col = 0; col < board.getCols(); col++) {
                if (board.getGrid()[row][col] == null) { // Если ячейка пустая
                    full = false; // Строка не полная
                    break; // Прерываем проверку этой строки
                }
            }

            // Если строка полная - добавляем ее в список
            if (full) {
                rowsToClear.add(row);
            }
        }

        // Если нашли хотя бы одну полную строку
        if (!rowsToClear.isEmpty()) {
            flashStart = System.currentTimeMillis(); // Запоминаем время начала
            shouldClear = false; // Сначала мигаем, потом удаляем
            clearing = true;     // Устанавливаем флаг очистки
        }
    }

    // Отрисовка эффекта мигания
    public void draw(Graphics g) {
        if (rowsToClear.isEmpty() || shouldClear) return; // Не рисуем, если нет строк или пора очищать

        long time = System.currentTimeMillis() - flashStart;
        if (time > 500) return; // Не рисуем после завершения анимации (500 мс)

        // Мигание: видимый/невидимый каждые 100 мс
        // (time / 100) % 2 == 0: true = видимый, false = невидимый
        boolean visible = (time / 100) % 2 == 0;

        // Рисуем только в "видимые" моменты
        if (visible) {
            for (int row : rowsToClear) {
                int y = row * Constants.BLOCK_SIZE; // Вычисляем Y-координату строки

                // 1. Рисуем полупрозрачный белый прямоугольник поверх строки
                g.setColor(new Color(255, 255, 255, 199)); // Белый с прозрачностью ~78%
                g.fillRect(0, y,                               // X, Y
                        Constants.COLS * Constants.BLOCK_SIZE, // Ширина = вся строка
                        Constants.BLOCK_SIZE);                 // Высота = один блок

                // 2. Рисуем красную рамку вокруг строки
                g.setColor(Color.RED);
                g.drawRect(0, y,                               // X, Y
                        Constants.COLS * Constants.BLOCK_SIZE - 1, // Ширина -1 для рамки
                        Constants.BLOCK_SIZE - 1);             // Высота -1 для рамки
            }
        }
    }

    // Фактическое удаление строк (после завершения анимации)
    public void finish() {
        if (rowsToClear.isEmpty()) return; // Если нет строк - ничего не делаем

        // Сортируем строки сверху вниз для правильного удаления
        // (Важно удалять снизу вверх, чтобы не нарушить индексы)
        rowsToClear.sort(Integer::compareTo);

        // Очищаем все строки
        clearLines(rowsToClear);

        // Сбрасываем состояние эффекта
        rowsToClear.clear();
        shouldClear = false;
        clearing = false;

        // После очистки проверяем еще раз - возможно, образовались новые полные строки
        // (это происходит, когда после падения блоков образуется новая полная строка)
        startChecking();
    }

    // Логика удаления строк и пересчета счета
    private void clearLines(List<Integer> rows) {
        if (rows.isEmpty()) return; // Защита от пустого списка

        Color[][] grid = board.getGrid(); // Получаем сетку поля
        int linesCleared = rows.size();   // Сколько строк очищено

        // Очищаем строки снизу вверх (чтобы не нарушить индексы)
        for (int i = rows.size() - 1; i >= 0; i--) {
            int row = rows.get(i); // Получаем номер строки для удаления

            // Смещаем все строки выше вниз (на место удаленной строки)
            for (int r = row; r > 0; r--) {
                // Копируем строку выше (r-1) на текущую позицию (r)
                System.arraycopy(grid[r - 1], 0, grid[r], 0, board.getCols());
            }

            // Очищаем самую верхнюю строку (она теперь пустая)
            grid[0] = new Color[board.getCols()];

            // Обновляем индексы оставшихся строк (они сместились вниз)
            for (int j = 0; j < i; j++) {
                if (rows.get(j) < row) { // Если строка была выше удаляемой
                    rows.set(j, rows.get(j) + 1); // Увеличиваем ее индекс
                }
            }
        }

        // Подсчитываем очки (больше очков за несколько строк одновременно)
        int points = 0;
        switch (linesCleared) {
            case 1: points = Constants.POINTS_PER_LINE; break;           // 100 очков
            case 2: points = Constants.POINTS_PER_LINE * 3; break;       // 300 очков (вместо 200)
            case 3: points = Constants.POINTS_PER_LINE * 5; break;       // 500 очков (вместо 300)
            case 4: points = Constants.POINTS_PER_LINE * 8; break;       // 800 очков (вместо 400) - тетрис!
        }

        // Обновляем статистику на поле
        board.setClearedLines(board.getClearedLines() + linesCleared); // + количество линий
        board.setScore(board.getScore() + points);                     // + очки
    }

    // Методы для проверки состояния эффекта
    public boolean isActive() {
        return !rowsToClear.isEmpty(); // Эффект активен, если есть строки для очистки
    }

    public boolean shouldClear() {
        return shouldClear; // Пора ли выполнять фактическое удаление
    }

    // Сброс эффекта (при перезапуске игры)
    public void reset() {
        rowsToClear.clear(); // Очищаем список строк
        shouldClear = false; // Сбрасываем флаги
        clearing = false;
    }
}