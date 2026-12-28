package com.otel.yonetim.repository;

import com.otel.yonetim.entity.Misafir;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface MisafirRepository extends JpaRepository<Misafir, Integer> {
    Optional<Misafir> findByEposta(String eposta);
    Optional<Misafir> findByTcPasaportNo(String tcPasaportNo);
    boolean existsByEposta(String eposta);
    boolean existsByTcPasaportNo(String tcPasaportNo);
}
