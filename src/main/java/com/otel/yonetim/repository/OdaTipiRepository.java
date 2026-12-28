package com.otel.yonetim.repository;

import com.otel.yonetim.entity.OdaTipi;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface OdaTipiRepository extends JpaRepository<OdaTipi, Integer> {
    Optional<OdaTipi> findByTipAdi(String tipAdi);
    boolean existsByTipAdi(String tipAdi);
}
