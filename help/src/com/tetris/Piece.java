package com.tetris;
import java.awt.Color;

public class Piece {
    public int[][] shape;
    public Color color;
    public Piece(int[][] shape, Color color) {
        // Глубокое копирование массива формы
        this.shape = new int[shape.length][];
        for (int i = 0; i < shape.length; i++) {
            // Копирование каждой строки массива
            this.shape[i] = shape[i].clone();
        }
        this.color = color;
    }
    public int[][] rotateShape() {
        // Определяем размеры исходной матрицы
        int h = shape.length;      // Высота (количество строк)
        int w = shape[0].length;   // Ширина (количество столбцов)

        // Создаем новую матрицу с перевернутыми размерами
        // При повороте 90° высота и ширина меняются местами
        int[][] res = new int[w][h];

        // Алгоритм поворота матрицы на 90° по часовой стрелке:
        // Элемент [r][c] переходит в позицию [c][h-1-r]
        for (int r = 0; r < h; r++) {
            for (int c = 0; c < w; c++) {
                // Преобразование координат:
                // - столбец становится строкой (c -> индекс строки)
                // - строка становится столбцом, отсчитанным снизу (h-1-r -> индекс столбца)
                res[c][h - 1 - r] = shape[r][c];
            }
        }
        return res;
    }
}

