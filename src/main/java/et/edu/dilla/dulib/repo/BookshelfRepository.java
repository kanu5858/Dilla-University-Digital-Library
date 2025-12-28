package et.edu.dilla.dulib.repo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import et.edu.dilla.dulib.db.Database;
import et.edu.dilla.dulib.model.SavedBook;

public final class BookshelfRepository {

    private final Database database;

    public BookshelfRepository(Database database) {
        this.database = database;
    }

    public void add(long userId, long bookId) {
        String sql = "INSERT INTO user_bookshelf(user_id, book_id) VALUES (?, ?) ON CONFLICT DO NOTHING";
        try (Connection c = database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setLong(2, bookId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void remove(long userId, long bookId) {
        String sql = "DELETE FROM user_bookshelf WHERE user_id = ? AND book_id = ?";
        try (Connection c = database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setLong(2, bookId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<SavedBook> list(long userId) {
        String sql = "SELECT sb.id, sb.openlibrary_key, sb.title, sb.authors, sb.cover_id, sb.first_publish_year, sb.source, sb.file_path, sb.college, sb.department, sb.category " +
                "FROM user_bookshelf ub " +
                "JOIN saved_book sb ON sb.id = ub.book_id " +
                "WHERE ub.user_id = ? " +
                "ORDER BY ub.saved_at DESC";

        try (Connection c = database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                List<SavedBook> out = new ArrayList<>();
                while (rs.next()) {
                    out.add(new SavedBook(
                            rs.getLong("id"),
                            rs.getString("openlibrary_key"),
                            rs.getString("title"),
                            rs.getString("authors"),
                            (Integer) rs.getObject("cover_id"),
                            (Integer) rs.getObject("first_publish_year"),
                            rs.getString("source"),
                            rs.getString("file_path"),
                            rs.getString("college"),
                            rs.getString("department"),
                            rs.getString("category")
                    ));
                }
                return out;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
