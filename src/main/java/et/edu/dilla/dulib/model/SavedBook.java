package et.edu.dilla.dulib.model;

public record SavedBook(
        long id,
        String openLibraryKey,
        String title,
        String authors,
        Integer coverId,
        Integer firstPublishYear,
        String source,
        String filePath,
        String college,
        String department,
        String category
) {
}
