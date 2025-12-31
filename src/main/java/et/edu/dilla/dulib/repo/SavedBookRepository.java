package et.edu.dilla.dulib.repo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import et.edu.dilla.dulib.db.Database;
import et.edu.dilla.dulib.model.BookSearchItem;
import et.edu.dilla.dulib.model.SavedBook;

public final class SavedBookRepository {

    private final Database database;

    public SavedBookRepository(Database database) {
        this.database = database;
    }

    public List<BookSearchItem> search(String query, int limit) {
        String sql = "SELECT openlibrary_key, title, authors, cover_id, first_publish_year, college, department FROM saved_book " +
                "WHERE title ILIKE ? OR authors ILIKE ? LIMIT ?";

        try (Connection c = database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            String q = "%" + query + "%";
            ps.setString(1, q);
            ps.setString(2, q);
            ps.setInt(3, limit);

            try (ResultSet rs = ps.executeQuery()) {
                List<BookSearchItem> results = new ArrayList<>();
                while (rs.next()) {
                    String key = rs.getString("openlibrary_key");
                    String title = rs.getString("title");
                    String authors = rs.getString("authors");
                    Integer coverId = (Integer) rs.getObject("cover_id");
                    Integer year = (Integer) rs.getObject("first_publish_year");
                    String college = rs.getString("college");
                    String department = rs.getString("department");
                    results.add(new BookSearchItem(key, title, authors, coverId, year, college, department));
                }
                return results;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Optional<SavedBook> findByOpenLibraryKey(String openLibraryKey) {
        String sql = "SELECT id, openlibrary_key, title, authors, cover_id, first_publish_year, source, file_path, college, department, category FROM saved_book WHERE openlibrary_key = ?";
        try (Connection c = database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, openLibraryKey);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(map(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public SavedBook upsert(BookSearchItem item, String category) {
        String sql = "INSERT INTO saved_book(openlibrary_key, title, authors, cover_id, first_publish_year, college, department, source, file_path, category) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, 'admin', ?, ?) " +
                "ON CONFLICT (openlibrary_key) DO UPDATE SET " +
                "title = EXCLUDED.title, authors = EXCLUDED.authors, cover_id = EXCLUDED.cover_id, first_publish_year = EXCLUDED.first_publish_year, " +
                "college = EXCLUDED.college, department = EXCLUDED.department, source = EXCLUDED.source, file_path = EXCLUDED.file_path, category = EXCLUDED.category " +
                "RETURNING id, openlibrary_key, title, authors, cover_id, first_publish_year, source, file_path, college, department, category";

        try (Connection c = database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, item.openLibraryKey());
            ps.setString(2, item.title());
            ps.setString(3, item.authors());
            if (item.coverId() == null) {
                ps.setObject(4, null);
            } else {
                ps.setInt(4, item.coverId());
            }
            if (item.firstPublishYear() == null) {
                ps.setObject(5, null);
            } else {
                ps.setInt(5, item.firstPublishYear());
            }
            ps.setString(6, item.college());
            ps.setString(7, item.department());
            // Extract file path from URI if possible, otherwise use URI
            String filePath = item.openLibraryKey();
            if (filePath.startsWith("file:///")) {
                filePath = filePath.substring(8);
            }
            ps.setString(8, filePath);
            ps.setString(9, category);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalStateException("Upsert did not return row");
                }
                return map(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<SavedBook> listAll() {
        String sql = "SELECT id, openlibrary_key, title, authors, cover_id, first_publish_year, source, file_path, college, department, category FROM saved_book ORDER BY title";
        
        try (Connection c = database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            
            try (ResultSet rs = ps.executeQuery()) {
                List<SavedBook> results = new ArrayList<>();
                while (rs.next()) {
                    results.add(map(rs));
                }
                return results;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<SavedBook> listAdminBooks() {
        String sql = "SELECT id, openlibrary_key, title, authors, cover_id, first_publish_year, source, file_path, college, department, category FROM saved_book WHERE source = 'admin' ORDER BY title";
        
        try (Connection c = database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            
            try (ResultSet rs = ps.executeQuery()) {
                List<SavedBook> results = new ArrayList<>();
                while (rs.next()) {
                    results.add(map(rs));
                }
                return results;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<SavedBook> listByCollege(String college) {
        String sql = "SELECT id, openlibrary_key, title, authors, cover_id, first_publish_year, source, file_path, college, department, category FROM saved_book WHERE source = 'admin' AND college = ? ORDER BY title";
        
        try (Connection c = database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, college);
            
            try (ResultSet rs = ps.executeQuery()) {
                List<SavedBook> results = new ArrayList<>();
                while (rs.next()) {
                    results.add(map(rs));
                }
                return results;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<SavedBook> listByCollegeAndDepartment(String college, String department) {
        String sql = "SELECT id, openlibrary_key, title, authors, cover_id, first_publish_year, source, file_path, college, department, category FROM saved_book WHERE source = 'admin' AND college = ? AND department = ? ORDER BY title";
        
        try (Connection c = database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, college);
            ps.setString(2, department);
            
            try (ResultSet rs = ps.executeQuery()) {
                List<SavedBook> results = new ArrayList<>();
                while (rs.next()) {
                    results.add(map(rs));
                }
                return results;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean deleteBook(long bookId) {
        String sql = "DELETE FROM saved_book WHERE id = ?";
        
        try (Connection c = database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, bookId);
            
            int affectedRows = ps.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private static SavedBook map(ResultSet rs) throws SQLException {
        return new SavedBook(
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
        );
    }
}
