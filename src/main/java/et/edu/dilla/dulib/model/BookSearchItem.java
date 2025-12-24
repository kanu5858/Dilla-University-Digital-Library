package et.edu.dilla.dulib.model;

public record BookSearchItem(
        String openLibraryKey,
        String title,
        String authors,
        Integer coverId,
        Integer firstPublishYear
) {
}
