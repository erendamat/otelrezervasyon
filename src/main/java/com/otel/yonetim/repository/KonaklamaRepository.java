package com.otel.yonetim.repository;

import com.otel.yonetim.entity.Konaklama;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface KonaklamaRepository extends JpaRepository<Konaklama, Integer> {
    Optional<Konaklama> findByRezervasyon_RezervasyonId(Integer rezervasyonId);
    boolean existsByRezervasyon_RezervasyonId(Integer rezervasyonId);

    @Query("""
        SELECT k FROM Konaklama k
        JOIN FETCH k.rezervasyon r
        JOIN FETCH r.misafir
        JOIN FETCH r.oda o
        JOIN FETCH o.odaTipi
        JOIN FETCH k.girisPersonel
        LEFT JOIN FETCH k.cikisPersonel
        ORDER BY k.gercekGirisZamani DESC
        """)
    List<Konaklama> findAllWithDetails();

    @Query("""
        SELECT k FROM Konaklama k
        JOIN FETCH k.rezervasyon r
        JOIN FETCH r.misafir
        JOIN FETCH r.oda o
        JOIN FETCH o.odaTipi
        JOIN FETCH k.girisPersonel
        LEFT JOIN FETCH k.cikisPersonel
        WHERE r.misafir.misafirId = :misafirId
        ORDER BY k.gercekGirisZamani DESC
        """)
    List<Konaklama> findByMisafirIdWithDetails(@Param("misafirId") Integer misafirId);
}
