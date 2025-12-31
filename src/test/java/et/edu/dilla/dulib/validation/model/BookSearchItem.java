package et.edu.dilla.dulib.model;

public record BookSearchItem(
        String openLibraryKey,
        String title,
        String authors,
        Integer coverId,
        Integer firstPublishYear,
        String college,
        String department
) {
    public BookSearchItem(String openLibraryKey, String title, String authors, Integer coverId, Integer firstPublishYear) {
        this(openLibraryKey, title, authors, coverId, firstPublishYear, null, null);
    }
}
