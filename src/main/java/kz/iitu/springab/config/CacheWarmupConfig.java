package kz.iitu.springab.config;

import kz.iitu.springab.catalog.CatalogueService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

import java.util.concurrent.TimeUnit;

@Configuration(proxyBeanMethods = false)
@EnableScheduling
public class CacheWarmupConfig {

    private static final Logger log =
            LoggerFactory.getLogger(CacheWarmupConfig.class);

    private final CatalogueService catalogueService;

    public CacheWarmupConfig(CatalogueService catalogueService) {
        this.catalogueService = catalogueService;
    }

    @Bean
    public ThreadPoolTaskScheduler taskScheduler() {
        ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
        scheduler.setPoolSize(1);
        scheduler.setThreadNamePrefix("sched-");
        return scheduler;
    }

    @Scheduled(initialDelay = 5, fixedDelay = 300, timeUnit = TimeUnit.SECONDS)
    public void warmCatalogueCache() {
        int allBooks = catalogueService.search(null).size();
        int arafatBooks = catalogueService.search("Arafat").size();

        log.info("CACHE WARMUP DONE: allBooks={}, author=Arafat, matches={}, thread={}",
                allBooks, arafatBooks, Thread.currentThread().getName());
    }
}