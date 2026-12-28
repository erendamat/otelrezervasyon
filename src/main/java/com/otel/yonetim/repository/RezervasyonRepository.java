package com.otel.yonetim.repository;

import com.otel.yonetim.entity.Rezervasyon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface RezervasyonRepository extends JpaRepository<Rezervasyon, Integer> {
    @Query("SELECT r FROM Rezervasyon r JOIN FETCH r.misafir JOIN FETCH r.oda o JOIN FETCH o.odaTipi ORDER BY r.girisTarihi DESC, r.rezervasyonId DESC")
    List<Rezervasyon> findAllWithDetails();

    @Query("SELECT r FROM Rezervasyon r JOIN FETCH r.misafir JOIN FETCH r.oda o JOIN FETCH o.odaTipi WHERE r.misafir.misafirId = :misafirId ORDER BY r.girisTarihi DESC")
    List<Rezervasyon> findByMisafirIdWithDetails(@Param("misafirId") Integer misafirId);
}
