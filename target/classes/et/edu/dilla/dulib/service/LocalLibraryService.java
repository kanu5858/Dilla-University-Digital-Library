package et.edu.dilla.dulib.service;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import et.edu.dilla.dulib.model.BookSearchItem;
import et.edu.dilla.dulib.repo.SavedBookRepository;

public class LocalLibraryService implements BookSearchService {

    private final SavedBookRepository savedRepo;

    public LocalLibraryService(SavedBookRepository savedRepo) {
        this.savedRepo = savedRepo;
    }

    @Override
    public CompletableFuture<List<BookSearchItem>> search(String query, int limit) {
        return CompletableFuture.supplyAsync(() -> {
            return savedRepo.search(query, limit);
        });
    }

    @Override
    public String getServiceName() {
        return "Dilla Local Library";
    }

    @Override
    public boolean isAvailable() {
        return true;
    }
}
