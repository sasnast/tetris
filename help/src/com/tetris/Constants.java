package com.tetris;
public class Constants {
    public static final int COLS = 10;                                              // Количество столбцов (ширина поля)
    public static final int ROWS = 20;                                              // Количество строк (высота поля)
    public static final int BLOCK_SIZE = 30;                                        // Размер одной клетки (блока) в пикселях
    public static final int SIDE_PANEL_WIDTH = 200;                                 // Ширина боковой панели для отображения информации
    public static final int PANEL_WIDTH = COLS * BLOCK_SIZE + SIDE_PANEL_WIDTH;     // Общая ширина окна
    public static final int PANEL_HEIGHT = ROWS * BLOCK_SIZE;                       // Высота окна (без верхней панели)
    public static final int INIT_DELAY_MS = 500;                                    // Начальная задержка между падениями фигур (в миллисекундах)
    public static final int INFO_PANEL_X = COLS * BLOCK_SIZE + 10;                  // X-координата начала информационной панели
    public static final int POINTS_PER_LINE = 100;                                  // Количество очков за каждую очищенную линию
}