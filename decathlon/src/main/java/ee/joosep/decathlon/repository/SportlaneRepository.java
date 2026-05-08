package ee.joosep.decathlon.repository;

import ee.joosep.decathlon.entity.Sportlane;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface SportlaneRepository extends JpaRepository<Sportlane, Long> {
    Page<Sportlane> findByRiik(String riik, Pageable pageable);
    Page<Sportlane> findAll(Pageable pageable);

    @Query("SELECT s FROM Sportlane s LEFT JOIN Tulemus t ON t.sportlane.id = s.id WHERE (:riik IS NULL OR s.riik = :riik) GROUP BY s.id ORDER BY COALESCE(SUM(t.punktid), 0) ASC")
    Page<Sportlane> findAllSortedByPunktidAsc(String riik, Pageable pageable);

    @Query("SELECT s FROM Sportlane s LEFT JOIN Tulemus t ON t.sportlane.id = s.id WHERE (:riik IS NULL OR s.riik = :riik) GROUP BY s.id ORDER BY COALESCE(SUM(t.punktid), 0) DESC")
    Page<Sportlane> findAllSortedByPunktidDesc(String riik, Pageable pageable);
}