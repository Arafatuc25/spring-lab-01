package kz.iitu.springab.catalog;

import kz.iitu.springab.config.CacheConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringJUnitConfig(CatalogueServiceCacheTest.TestConfig.class)
class CatalogueServiceCacheTest {

    @Configuration(proxyBeanMethods = false)
    @Import({CacheConfig.class, CatalogueService.class})
    static class TestConfig {

        @Bean
        CaffeineCacheManager cacheManager() {
            return new CaffeineCacheManager("catalogueSearch");
        }
    }

    @Autowired
    private CatalogueService catalogueService;

    @MockitoBean
    private BookService bookService;

    @Test
    void repeatedSearchCallsBookServiceOnlyOnce() {
        String author = "Joshua Bloch";
        List<Book> expected = List.of(
                new Book(1L, "Effective Java", author, 2018)
        );
        when(bookService.findAll(author)).thenReturn(expected);

        // Первый поиск: результата ещё нет в кэше.
        assertEquals(expected, catalogueService.search(author));

        // Второй поиск: результат должен прийти из кэша.
        assertEquals(expected, catalogueService.search(author));

        verify(bookService, times(1)).findAll(author);
    }
}