package com.tetris;
import java.awt.Color;
import java.util.Random;

public class TetrominoFactory {
    // Генератор случайных чисел для выбора типа фигуры
    private final Random rnd = new Random();
    public Piece createRandom() {
        int idx = rnd.nextInt(7);
        return switch (idx) {
            case 0 -> createI(); // I-фигура
            case 1 -> createJ(); // J-фигура
            case 2 -> createL(); // L-фигура
            case 3 -> createO(); // O-фигура
            case 4 -> createS(); // S-фигура
            case 5 -> createT(); // T-фигура
            default -> createZ(); // Z-фигура (по умолчанию для idx = 6)
        };
    }

    private Piece createI() {
        int[][] s = {
                {0, 0, 0, 0},
                {1, 1, 1, 1},
                {0, 0, 0, 0},
                {0, 0, 0, 0}
        };
        return new Piece(s, new Color(0, 255, 255));
    }

    private Piece createJ() {
        int[][] s = {
                {1, 0, 0},
                {1, 1, 1},
                {0, 0, 0}
        };
        return new Piece(s, new Color(0, 0, 255));
    }

    private Piece createL() {
        int[][] s = {
                {0, 0, 1},
                {1, 1, 1},
                {0, 0, 0}
        };
        return new Piece(s, new Color(255, 165, 0));
    }

    private Piece createO() {
        int[][] s = {
                {1, 1},
                {1, 1}
        };
        return new Piece(s, new Color(255, 255, 0));
    }

    private Piece createS() {
        int[][] s = {
                {0, 1, 1},
                {1, 1, 0},
                {0, 0, 0}
        };
        return new Piece(s, new Color(0, 255, 0));
    }

    private Piece createT() {
        int[][] s = {
                {0, 1, 0},
                {1, 1, 1},
                {0, 0, 0}
        };
        return new Piece(s, new Color(128, 0, 128));
    }

    private Piece createZ() {
        int[][] s = {
                {1, 1, 0},
                {0, 1, 1},
                {0, 0, 0}
        };
        return new Piece(s, new Color(255, 0, 0));
    }
}