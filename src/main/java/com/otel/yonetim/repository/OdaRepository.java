package com.otel.yonetim.repository;

import com.otel.yonetim.entity.Oda;
import com.otel.yonetim.entity.enums.OdaDurum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface OdaRepository extends JpaRepository<Oda, Integer> {
    Optional<Oda> findByOdaNo(String odaNo);
    boolean existsByOdaNo(String odaNo);
    List<Oda> findByDurum(OdaDurum durum);
    List<Oda> findByOdaTipi_OdaTipiId(Integer odaTipiId);

    @Query("SELECT o FROM Oda o JOIN FETCH o.odaTipi ORDER BY o.kat, o.odaNo")
    List<Oda> findAllWithOdaTipi();
}
