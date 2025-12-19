package com.tetris;
import java.sql.*;

public class DatabaseManager {
    // Поля класса
    private Connection conn = null;           // Объект подключения к базе данных
    private boolean connected = false;        // Флаг успешности подключения

    // Конструктор: автоматически подключается к базе данных при создании объекта
    public DatabaseManager() {
        try {
            // Шаг 1: Загрузка драйвера JDBC для PostgreSQL
            Class.forName("org.postgresql.Driver");

            // Шаг 2: Параметры подключения
            String url = "jdbc:postgresql://localhost:5432/postgres"; // URL базы данных
            // localhost - сервер базы данных (локальный компьютер)
            // 5432 - стандартный порт PostgreSQL
            // postgres - имя базы данных

            // Шаг 3: Установление соединения с авторизацией
            conn = DriverManager.getConnection(url, "postgres", "5174");
            // "postgres" - имя пользователя
            // "5174" - пароль пользователя

            connected = true;                 // Подключение успешно
            System.out.println("Успешно подключено к PostgreSQL!");
        } catch (ClassNotFoundException e) {
            // Ошибка: драйвер PostgreSQL не найден в classpath
            System.err.println("PostgreSQL JDBC Driver не найден!");
        } catch (SQLException e) {
            // Ошибка подключения к базе данных
            System.err.println("Ошибка подключения к PostgreSQL: " + e.getMessage());
        }
    }

    // Проверяем состояние подключения к базе данных
    public boolean isConnected() {
        // Проверяем два условия: флаг connected И объект conn не null
        return connected && conn != null;
    }

    // Сохраняем результаты игры в базу данных
    public void saveGame(int lines, int score, int time) {
        // Проверяем, есть ли активное подключение
        if (!isConnected()) {
            System.out.println("Невозможно сохранить: нет подключения к БД");
            return; // Прерываем выполнение, если нет подключения
        }

        try {
            // SQL-запрос для вставки данных с параметрами
            // ? - параметры, которые будут установлены позже (защита от SQL-инъекций)
            String sql = "INSERT INTO highscores (lines, score, game_time) VALUES (?, ?, ?)";

            // Подготовка запроса с параметрами
            PreparedStatement stmt = conn.prepareStatement(sql);

            // Установка значений параметров (нумерация начинается с 1)
            stmt.setInt(1, lines);   // Первый параметр: количество линий
            stmt.setInt(2, score);   // Второй параметр: счет игрока
            stmt.setInt(3, time);    // Третий параметр: время игры в секундах

            // Выполнение запроса (вставка данных)
            stmt.executeUpdate();

            // Закрытие ресурсов
            stmt.close();

            System.out.println("Результат сохранен в БД: " + score + " очков");
        } catch (Exception e) {
            // Обработка любых ошибок при сохранении
            System.out.println("Ошибка сохранения: " + e.getMessage());
        }
    }

    // Получаем лучший счет из базы данных
    public int getBestScore() {
        // Проверяем подключение
        if (!isConnected()) {
            System.out.println("Нет подключения к БД, лучший счет: 0");
            return 0; // Возвращаем 0 при отсутствии подключения
        }

        try {
            // SQL-запрос для получения максимального счета
            // COALESCE(MAX(score), 0) - если нет записей, возвращает 0 вместо NULL
            String sql = "SELECT COALESCE(MAX(score), 0) as best FROM highscores";

            // Создание простого Statement (без параметров)
            Statement stmt = conn.createStatement();

            // Выполнение запроса и получение результата
            ResultSet rs = stmt.executeQuery(sql);
            int best = 0; // Значение по умолчанию
            // Переход к первой строке результата
            if (rs.next()) {
                // Получение значения из колонки "best"
                best = rs.getInt("best");
            }

            // Закрытие ресурсов (важно для предотвращения утечек памяти)
            rs.close();
            stmt.close();

            System.out.println("Лучший счет из БД: " + best);
            return best;
        } catch (Exception e) {
            // Обработка ошибок при получении данных
            System.out.println("Ошибка получения рекорда: " + e.getMessage());
            return 0; // Возвращаем 0 при ошибке
        }
    }
}