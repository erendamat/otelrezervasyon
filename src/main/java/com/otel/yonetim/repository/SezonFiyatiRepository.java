package com.otel.yonetim.repository;

import com.otel.yonetim.entity.SezonFiyati;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface SezonFiyatiRepository extends JpaRepository<SezonFiyati, Integer> {
    List<SezonFiyati> findByOdaTipi_OdaTipiIdOrderByBaslangicTarihiDesc(Integer odaTipiId);

    @Query("SELECT s FROM SezonFiyati s JOIN FETCH s.odaTipi ORDER BY s.baslangicTarihi DESC, s.odaTipi.odaTipiId ASC")
    List<SezonFiyati> findAllWithOdaTipi();
}
