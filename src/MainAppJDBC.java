import java.sql.*;

public class MainAppJDBC {
    private static Connection connection;
    private static Statement stmt;
    private static PreparedStatement psInsert;

    public static void main(String[] args) {

        try {
            connect();
        } catch (Exception e) {
            disconnect();
        }
    }

    public static void exCreateTable() throws SQLException {
        stmt.executeUpdate("CREATE TABLE IF NOT EXISTS students (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT, score INTEGER);");
    }

    public static void rollback() throws SQLException {
        stmt.executeUpdate("INSERT INTO students (name, score) VALUES ('Bob1', 80);");
        Savepoint sp1 = connection.setSavepoint();
        stmt.executeUpdate("INSERT INTO students (name, score) VALUES ('Bob2', 100);");
        connection.rollback(sp1);
        stmt.executeUpdate("INSERT INTO students (name, score) VALUES ('Bob3', 200);");
        connection.commit();
    }

    public static void exInsert() throws SQLException {
        stmt.executeUpdate("INSERT INTO students (name, score) VALUES ('Bob4', 80);");
        stmt.executeUpdate("INSERT INTO students (name, score) " +
                "VALUES ('Bob5', 80), ('Bob6', 100), ('Bob7', 200);");
    }

    public static void exUpdate() throws SQLException {
        stmt.executeUpdate("UPDATE students SET score = 100 WHERE score >100;");
    }

    public static void exDelete() throws SQLException {
        stmt.executeUpdate("DELETE FROM students WHERE score == 100;");
    }

    public static void clearTable() throws SQLException {
        stmt.executeUpdate("DELETE FROM students");
    }

    public static void exSelect() throws SQLException {
        ResultSet rs = stmt.executeQuery("SELECT name, score FROM students WHERE score> 60;");
        while (rs.next()) {
            System.out.println(rs.getString("name") + " " + rs.getInt("score"));
        }

        rs.close();
    }

    public static void prepareAllStatements() throws SQLException {
        psInsert = connection.prepareStatement("INSERT INTO students (name, score) VALUES ( ?, ? );");
    }

    public static void fillTable() throws SQLException {
        long begin = System.currentTimeMillis();
        connection.setAutoCommit(false);
        for (int i = 0; i < 1000; i++) {
            psInsert.setString(1, "Bob_" + i);
            psInsert.setInt(2, i * 15 % 100);
            psInsert.executeUpdate();
        }

        // connection.setAutoCommit(true);
        connection.commit();
        long end = System.currentTimeMillis();
        System.out.printf("Time: %d ms\n", end - begin);
    }

    // Пример того, как можно экономить на сетевом трафике
    public static void batchFillTable() throws SQLException {
        long begin = System.currentTimeMillis();
        connection.setAutoCommit(false);
        for (int i = 0; i < 1000; i++) {
            psInsert.setString(1, "Bob_" + i);
            psInsert.setInt(2, i * 15 % 100);
            // Собираем все 1000 запросов в пакет
            psInsert.addBatch();
        }

        // Теперь весь пакет данных отправляем в БД
        psInsert.executeBatch();
        connection.commit();
        long end = System.currentTimeMillis();
        System.out.printf("Time: %d ms\n", end - begin);
    }

    public static void connect() throws Exception {
        Class.forName("org.sqlite.JDBC");
        connection = DriverManager.getConnection("jdbc:sqlite:main.db");
        stmt = connection.createStatement();
    }

    public static void disconnect() {
        try {
            if (stmt != null) {
                stmt.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        try {
            if (psInsert != null) {
                psInsert.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        try {
            if (connection != null) {
                connection.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
