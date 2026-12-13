// BookRepository.java
// D. Singletary
// 11/24/24
// Database code for book manager
// Michael eodice 
// 12.13.26

package edu.cop3330c.bookmanager;

// add DB imports
import java.sql.*;
import java.util.*;

// utility class for managing DB connection
class DatabaseUtility {

    private static final String JDBC_URL =
            "jdbc:h2:mem:bookdb;DB_CLOSE_DELAY=-1";
    private static final String JDBC_USER = "sa";
    private static final String JDBC_PASSWORD = "";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
    }
}

public class BookRepository {

    public void initializeDatabase() {
        try (Connection connection = DatabaseUtility.getConnection();
             Statement statement = connection.createStatement()) {

            String createTableSQL = "CREATE TABLE IF NOT EXISTS books (" +
                                     "id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                                     "title VARCHAR(255) NOT NULL, " +
                                     "author VARCHAR(255))";
            statement.execute(createTableSQL);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void save(Book book) {
    String sql = "INSERT INTO books (title, author) VALUES (?, ?)";

    try (Connection connection = DatabaseUtility.getConnection();
         PreparedStatement statement = connection.prepareStatement(
                 sql, Statement.RETURN_GENERATED_KEYS)) {

        statement.setString(1, book.getTitle());
        statement.setString(2, book.getAuthor());
        statement.executeUpdate();

        try (ResultSet keys = statement.getGeneratedKeys()) {
            if (keys.next()) {
                book.setId(keys.getLong(1));
            }
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
}

    public List<Book> findAll() {
    List<Book> books = new ArrayList<>();

    try (Connection connection = DatabaseUtility.getConnection();
         Statement statement = connection.createStatement();
         ResultSet result = statement.executeQuery("SELECT * FROM books")) {

        while (result.next()) {
            books.add(new Book(
                result.getLong("id"),
                result.getString("title"),
                result.getString("author")
            ));
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }

    return books;
}

    public Book findById(Long id) {
    String sql = "SELECT * FROM books WHERE id = ?";

    try (Connection connection = DatabaseUtility.getConnection();
         PreparedStatement statement = connection.prepareStatement(sql)) {

        statement.setLong(1, id);

        try (ResultSet result = statement.executeQuery()) {
            if (result.next()) {
                return new Book(
                    result.getLong("id"),
                    result.getString("title"),
                    result.getString("author")
                );
            }
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }

    return null;
}

    public void delete(Book book) {
    String sql = "DELETE FROM books WHERE id = ?";

    try (Connection connection = DatabaseUtility.getConnection();
         PreparedStatement statement = connection.prepareStatement(sql)) {

        statement.setLong(1, book.getId());
        statement.executeUpdate();

    } catch (SQLException e) {
        e.printStackTrace();
    }
}
}
