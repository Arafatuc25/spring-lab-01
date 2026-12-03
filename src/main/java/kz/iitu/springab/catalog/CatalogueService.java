package kz.iitu.springab.catalog;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CatalogueService {

    private final BookService bookService;

    public CatalogueService(BookService bookService) {
        this.bookService = bookService;
    }

    @Cacheable(cacheNames = "catalogueSearch", key = "#p0 == null ? '' : #p0.trim()")
    public List<Book> search(String author) {
        String filter = (author == null || author.trim().isEmpty())
                ? null
                : author.trim();

        return List.copyOf(bookService.findAll(filter));
    }
}