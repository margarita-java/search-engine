package searchengine.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import searchengine.model.Lemma;

import java.util.Optional;

public interface LemmaRepository extends JpaRepository<Lemma, Long> {

    @Query("SELECT l FROM Lemma l WHERE l.lemma = :lemma AND l.site.id = :siteId")
    Optional<Lemma> findByLemmaAndSiteId(String lemma, Long siteId);

    int countBySiteId(Long siteId);
}
