package com.otel.yonetim.repository;

import com.otel.yonetim.entity.KonaklamaHizmeti;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface KonaklamaHizmetiRepository extends JpaRepository<KonaklamaHizmeti, Integer> {
    @Query("SELECT kh FROM KonaklamaHizmeti kh JOIN FETCH kh.ekHizmet JOIN FETCH kh.konaklama ORDER BY kh.hizmetTarihi DESC")
    List<KonaklamaHizmeti> findAllWithDetails();

    @Query("SELECT kh FROM KonaklamaHizmeti kh JOIN FETCH kh.ekHizmet JOIN FETCH kh.konaklama WHERE kh.konaklama.konaklamaId = :konaklamaId ORDER BY kh.hizmetTarihi DESC")
    List<KonaklamaHizmeti> findByKonaklamaIdWithDetails(@Param("konaklamaId") Integer konaklamaId);
}
