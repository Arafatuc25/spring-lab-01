package kz.iitu.springab.catalog;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class SearchIndexService {

    private static final Logger log =
            LoggerFactory.getLogger(SearchIndexService.class);

    private final BookRepository repository;
    private final Map<Long, String> searchIndex = new ConcurrentHashMap<>();

    public SearchIndexService(BookRepository repository) {
        this.repository = repository;
    }

    public record BookChanged(long bookId) {
    }

    @Async("indexExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void updateIndex(BookChanged event) {
        log.info("INDEX CALLER: bookId={}, thread={}",
                event.bookId(), Thread.currentThread().getName());

        this.rebuildIndex(event.bookId());
    }

    public void rebuildIndex(long id) {
        String thread = Thread.currentThread().getName();
        log.info("INDEX START: bookId={}, thread={}", id, thread);

        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("INDEX INTERRUPTED: bookId={}", id);
            return;
        }

        repository.findById(id).ifPresentOrElse(
                book -> searchIndex.put(
                        id,
                        (book.title() + " " + book.author()).toLowerCase(Locale.ROOT)
                ),
                () -> searchIndex.remove(id)
        );

        log.info("INDEX DONE: bookId={}, thread={}", id, thread);
    }
}