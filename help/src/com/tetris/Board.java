package com.tetris;
import java.awt.Color;

public class Board {
    // Поля класса
    private final int rows, cols;          // Размеры игрового поля (строки и колонки)
    private Color[][] grid;                // Двумерный массив для хранения зафиксированных блоков (цвета)
    private Piece current;                 // Текущая падающая фигура
    private int curRow, curCol;            // Текущая позиция фигуры на поле (верхний левый угол)
    private final TetrominoFactory factory = new TetrominoFactory(); // Фабрика для создания фигур
    private int clearedLines = 0;          // Количество очищенных линий
    private int score = 0;                 // Текущий счет игрока

    // Конструктор: создает игровое поле заданного размера
    public Board(int rows, int cols) {
        this.rows = rows;                  // Инициализация количества строк
        this.cols = cols;                  // Инициализация количества колонок
        grid = new Color[rows][cols];      // Создание пустого игрового поля (все null)
    }

    // Создание новой случайной фигуры в верхней части поля
    public boolean spawnNextPiece() {
        current = factory.createRandom();  // Создание случайной фигуры через фабрику
        curRow = 0;                        // Начальная позиция: верх поля
        curCol = cols / 2 - 2;             // Центрирование по горизонтали (примерно)
        // Проверка, можно ли разместить фигуру (если нет - игра окончена)
        return canPlace(current.shape, curRow, curCol);
    }

    // Движение фигуры вниз на одну клетку
    public boolean stepDown() {
        // Проверяем, можно ли опустить фигуру
        if (canPlace(current.shape, curRow + 1, curCol)) {
            curRow++;                       // Перемещаем фигуру вниз
            return true;                    // Успешно перемещено
        }
        return false;                       // Движение невозможно (фигура достигла дна)
    }

    // Движение фигуры влево
    public void moveLeft() {
        // Проверяем возможность движения и перемещаем
        if (canPlace(current.shape, curRow, curCol - 1)) curCol--;
    }

    // Движение фигуры вправо
    public void moveRight() {
        // Проверяем возможность движения и перемещаем
        if (canPlace(current.shape, curRow, curCol + 1)) curCol++;
    }

    // Поворот фигуры на 90 градусов
    public void rotate() {
        int[][] rotated = current.rotateShape(); // Получаем повернутую форму
        // Если повернутую форму можно разместить на текущей позиции
        if (canPlace(rotated, curRow, curCol)) {
            current.shape = rotated;        // Обновляем форму фигуры
        }
    }

    // Мгновенное падение фигуры до самого низа
    public void drop() {
        // Продолжаем опускать фигуру, пока это возможно
        while (stepDown()) {}
    }

    // Фиксация текущей фигуры на игровом поле
    public void lockPiece() {
        // Проходим по всем клеткам фигуры
        for (int r = 0; r < current.shape.length; r++) {
            for (int c = 0; c < current.shape[r].length; c++) {
                if (current.shape[r][c] != 0) { // Если клетка фигуры не пустая
                    int br = curRow + r;         // Абсолютная позиция на поле (строка)
                    int bc = curCol + c;         // Абсолютная позиция на поле (колонка)

                    // Проверка границ (на всякий случай)
                    if (br >= 0 && br < rows && bc >= 0 && bc < cols) {
                        grid[br][bc] = current.color; // Записываем цвет фигуры в поле
                    }
                }
            }
        }
    }

    // Проверка возможности размещения фигуры в указанной позиции
    public boolean canPlace(int[][] shape, int r0, int c0) {
        // Проходим по всем клеткам формы фигуры
        for (int r = 0; r < shape.length; r++) {
            for (int c = 0; c < shape[r].length; c++) {
                if (shape[r][c] != 0) {           // Если клетка фигуры не пустая
                    int rr = r0 + r;              // Абсолютная строка на поле
                    int cc = c0 + c;              // Абсолютная колонка на поле

                    // Проверка выхода за границы поля:
                    if (cc < 0 || cc >= cols || rr >= rows) return false; // Влево/вправо/вниз

                    // Проверка наложения на другие фигуры (если строка в пределах поля)
                    if (rr >= 0 && grid[rr][cc] != null) return false;
                }
            }
        }
        return true; // Все проверки пройдены - размещение возможно
    }

    // Сброс игрового поля к начальному состоянию
    public void reset() {
        grid = new Color[rows][cols];      // Очищаем поле
        clearedLines = 0;                  // Сбрасываем счетчик линий
        score = 0;                         // Сбрасываем счет
    }

    // Геттеры (методы для получения значений полей)
    public int getClearedLines() { return clearedLines; } // Количество очищенных линий
    public int getScore() { return score; }               // Текущий счет
    public Color[][] getGrid() { return grid; }           // Игровое поле
    public Piece getCurrent() { return current; }         // Текущая фигура
    public int getCurRow() { return curRow; }             // Текущая строка фигуры
    public int getCurCol() { return curCol; }             // Текущая колонка фигуры
    public int getRows() { return rows; }                 // Высота поля
    public int getCols() { return cols; }                 // Ширина поля

    // Сеттеры для LineClearEffect (позволяют изменять значения извне)
    public void setClearedLines(int lines) {
        this.clearedLines = lines;         // Установка количества очищенных линий
    }

    public void setScore(int score) {
        this.score = score;                // Установка счета
    }
}