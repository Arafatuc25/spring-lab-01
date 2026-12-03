package kz.iitu.springab.web;

import kz.iitu.springab.catalog.Book;
import kz.iitu.springab.catalog.BookService;
import kz.iitu.springab.catalog.CatalogueService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/books")
public class BookRestController {

    private final BookService service;
    private final CatalogueService catalogueService;

    public BookRestController(BookService service, CatalogueService catalogueService) {
        this.service = service;
        this.catalogueService = catalogueService;
    }

    @GetMapping
    public List<Book> list(
            @RequestParam(required = false) String author,
            @RequestParam(defaultValue = "10") int limit) {

        return catalogueService.search(author)
                .stream()
                .limit(limit)
                .toList();
    }

    @GetMapping("/stats")
    public Map<String, Object> stats() {
        List<Book> books = service.findAll(null);

        Integer earliestYear = books.isEmpty()
                ? null
                : books.stream().mapToInt(Book::year).min().orElseThrow();

        Integer latestYear = books.isEmpty()
                ? null
                : books.stream().mapToInt(Book::year).max().orElseThrow();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("count", books.size());
        result.put("earliestYear", earliestYear);
        result.put("latestYear", latestYear);
        return result;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Book> find(@PathVariable long id) {
        Book book = service.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Book with id " + id + " was not found"));

        return ResponseEntity.ok(book);
    }

    @PostMapping
    public ResponseEntity<Book> create(@RequestBody Book book) {
        if (book.title() == null || book.title().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Book title must not be blank");
        }

        Book saved = service.create(book);
        return ResponseEntity
                .created(URI.create("/api/books/" + saved.id()))
                .body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Book> replace(
            @PathVariable long id,
            @RequestBody Book book) {

        return service.replace(id, book)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable long id) {
        if (service.delete(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}