package et.edu.dilla.dulib.service;

import java.util.List;

import et.edu.dilla.dulib.model.BookSearchItem;
import et.edu.dilla.dulib.model.SavedBook;
import et.edu.dilla.dulib.repo.BookshelfRepository;
import et.edu.dilla.dulib.repo.SavedBookRepository;

public final class BookService {

    private final SavedBookRepository savedBooks;
    private final BookshelfRepository bookshelf;

    public BookService(SavedBookRepository savedBooks, BookshelfRepository bookshelf) {
        this.savedBooks = savedBooks;
        this.bookshelf = bookshelf;
    }

    public void saveToBookshelf(long userId, BookSearchItem item) {
        // Default category for user saved books is 'Book'
        SavedBook saved = savedBooks.upsert(item, "Book");
        bookshelf.add(userId, saved.id());
    }

    public void saveAdminBook(BookSearchItem item, String category) {
        savedBooks.upsert(item, category);
    }

    public List<SavedBook> listBookshelf(long userId) {
        return bookshelf.list(userId);
    }

    public void removeFromBookshelf(long userId, long bookId) {
        bookshelf.remove(userId, bookId);
    }

    public int getUserBookCount(long userId) {
        return bookshelf.list(userId).size();
    }

    public List<SavedBook> getRecentBooks(long userId, int limit) {
        List<SavedBook> allBooks = bookshelf.list(userId);
        if (allBooks.size() <= limit) {
            return allBooks;
        }
        return allBooks.subList(0, limit);
    }

    public List<SavedBook> listAllBooks() {
        return savedBooks.listAll();
    }

    public List<SavedBook> listAdminBooks() {
        return savedBooks.listAdminBooks();
    }
}
