package kz.iitu.springab.catalog;

import kz.iitu.springab.config.CacheConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringJUnitConfig(CatalogueCacheEvictionTest.TestConfig.class)
class CatalogueCacheEvictionTest {

    @Configuration(proxyBeanMethods = false)
    @Import({CacheConfig.class, CatalogueService.class, BookService.class})
    static class TestConfig {

        @Bean
        CaffeineCacheManager cacheManager() {
            return new CaffeineCacheManager("catalogueSearch");
        }
    }

    @Autowired
    private CatalogueService catalogueService;

    @Autowired
    private BookService bookService;

    @MockitoBean
    private BookRepository repository;

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void creatingBookClearsCachedSearch() {
        String author = "Joshua Bloch";
        Book first = new Book(1L, "Effective Java", author, 2018, "admin");
        Book request = new Book(null, "Java Puzzlers", author, 2005);
        Book toSave = new Book(null, "Java Puzzlers", author, 2005, "admin");
        Book saved = new Book(2L, "Java Puzzlers", author, 2005, "admin");

        // Два состояния репозитория: до добавления книги и после.
        when(repository.findAll())
                .thenReturn(List.of(first))
                .thenReturn(List.of(first, saved));
        when(repository.save(toSave)).thenReturn(saved);

        // Два одинаковых поиска — только одно чтение из репозитория.
        assertEquals(List.of(first), catalogueService.search(author));
        assertEquals(List.of(first), catalogueService.search(author));
        verify(repository, times(1)).findAll();

        // Создаём книгу через настоящий BookService, где стоит @CacheEvict.
        assertEquals(saved, bookService.create(request));
        verify(repository).save(toSave);

        // Тот же поиск должен снова прочитать данные и вернуть обе книги.
        assertEquals(List.of(first, saved), catalogueService.search(author));
        verify(repository, times(2)).findAll();
    }
}