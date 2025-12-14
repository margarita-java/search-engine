package searchengine.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import searchengine.model.Page;
import searchengine.model.Site;
import searchengine.repository.LemmaRepository;
import searchengine.repository.PageIndexRepository;
import searchengine.repository.PageRepository;
import searchengine.repository.SiteRepository;

@Service
@RequiredArgsConstructor
public class SiteDeletionService {


    private final SiteRepository siteRepository;
    private final PageRepository pageRepository;
    private final LemmaRepository lemmaRepository;
    private final PageIndexRepository pageIndexRepository;

    @Transactional
    public void deleteSiteData(Site site) {
        site.getPages().size();
        site.getLemmas().size();

        for (Page page : site.getPages()) {
            pageIndexRepository.deleteAllByPage(page);
        }
        pageIndexRepository.flush();

        pageRepository.deleteAll(site.getPages());
        pageRepository.flush();

        lemmaRepository.deleteAll(site.getLemmas());
        lemmaRepository.flush();

        siteRepository.delete(site);
        siteRepository.flush();
    }
}
