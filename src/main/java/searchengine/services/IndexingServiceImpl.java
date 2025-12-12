package searchengine.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import searchengine.config.SiteConfig;
import searchengine.config.SitesList;
import searchengine.dto.statistics.IndexingResponse;
import searchengine.model.Site;
import searchengine.model.Status;
import searchengine.repository.SiteRepository;
import searchengine.siteparser.SiteMapBuilder;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;

@Service
@RequiredArgsConstructor
@Slf4j
public class IndexingServiceImpl implements IndexingService {

    private static final AtomicBoolean indexing = new AtomicBoolean(false);

    private final SitesList sitesList;
    private final SiteRepository siteRepository;
    private final SiteMapBuilder siteMapBuilder;
    private final PageIndexingService pageIndexingService;
    private final SiteDeletionService siteDeletionService;

    @Override
    public boolean isIndexing() {
        return indexing.get();
    }

    @Override
    public IndexingResponse startIndexing() {
        log.info("startIndexing called - currentFlag = {}", indexing.get());
        if (!indexing.compareAndSet(false, true)) {
            return new IndexingResponse(false, "Индексация уже запущена");
        }

        List<SiteConfig> configuredSites = Optional.ofNullable(sitesList)
                .map(SitesList::getSites)
                .orElse(List.of());

        if (configuredSites.isEmpty()) {
            indexing.set(false);
            return new IndexingResponse(false, "Список сайтов пуст. Проверьте конфигурацию.");
        }

        for (SiteConfig siteConfig : configuredSites) {
            try {
                Site existing = siteRepository.findByUrl(siteConfig.getUrl());
                if (existing != null) {
                    siteDeletionService.deleteSiteData(existing);
                }

                Site site = new Site();
                site.setUrl(siteConfig.getUrl());
                site.setName(siteConfig.getName());
                site.setStatus(Status.INDEXING);
                site.setStatusTime(LocalDateTime.now());
                site.setLastError(null);

                Site saved = siteRepository.saveAndFlush(site);

                indexSiteByIdAsync(saved.getId(), siteConfig);

            } catch (Exception e) {
                log.error("Error preparing indexing for site {}: {}", siteConfig.getUrl(), e.getMessage(), e);
            }
        }

        return new IndexingResponse(true);
    }

    @Async
    public void indexSiteByIdAsync(Long siteId, SiteConfig siteConfig) {
        indexSiteByIdTransactional(siteId, siteConfig);
    }

    @Transactional
    public void indexSiteByIdTransactional(Long siteId, SiteConfig siteConfig) {
        String url = siteConfig.getUrl();
        try {
            Site site = siteRepository.findById(siteId)
                    .orElseThrow(() -> new IllegalStateException("Site not found: id=" + siteId));

            List<String> pageUrls = siteMapBuilder.build(site);

            for (String pageUrl : pageUrls) {
                try {
                    String content = pageIndexingService.fetchPageContent(pageUrl);
                    String path = pageUrl.replaceFirst(url, "");
                    pageIndexingService.createOrUpdatePage(site, path, content);
                } catch (IOException e) {
                    log.error("Error indexing page {}: {}", pageUrl, e.getMessage());
                }
            }

            site.setStatus(Status.INDEXED);
            site.setStatusTime(LocalDateTime.now());
            siteRepository.save(site);
        } catch (Exception e) {
            log.error("Task error for site {}: {}", url, e.getMessage(), e);
            Site site = siteRepository.findByUrl(url);
            if (site != null) {
                site.setStatus(Status.FAILED);
                site.setLastError("Ошибка индексации: " + e.getMessage());
                site.setStatusTime(LocalDateTime.now());
                siteRepository.save(site);
            }
        }
    }

    @Override
    public IndexingResponse stopIndexing() {
        if (!indexing.get()) {
            return new IndexingResponse(false, "Индексация не запущена");
        }
        indexing.set(false);
        siteMapBuilder.stopAll();
        return new IndexingResponse(true);
    }

    @Override
    @Transactional
    public IndexingResponse indexPage(String url) {
        Site site = siteRepository.findAll().stream()
                .filter(s -> url.startsWith(s.getUrl()))
                .findFirst()
                .orElse(null);

        if (site == null) {
            return new IndexingResponse(false,
                    "Данная страница находится за пределами сайтов, указанных в конфигурационном файле");
        }

        String path = url.replaceFirst(site.getUrl(), "");
        try {
            String content = pageIndexingService.fetchPageContent(url);
            pageIndexingService.createOrUpdatePage(site, path, content);
        } catch (IOException e) {
            return new IndexingResponse(false, "Ошибка при получении страницы: " + e.getMessage());
        }

        return new IndexingResponse(true);
    }
}