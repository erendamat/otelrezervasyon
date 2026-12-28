package com.otel.yonetim.repository;

import com.otel.yonetim.entity.Odeme;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface OdemeRepository extends JpaRepository<Odeme, Integer> {
    @Query("SELECT o FROM Odeme o JOIN FETCH o.konaklama k JOIN FETCH k.rezervasyon r JOIN FETCH r.misafir ORDER BY o.odemeTarihi DESC")
    List<Odeme> findAllWithDetails();

    @Query("SELECT o FROM Odeme o JOIN FETCH o.konaklama k JOIN FETCH k.rezervasyon r JOIN FETCH r.misafir WHERE k.konaklamaId = :konaklamaId ORDER BY o.odemeTarihi DESC")
    List<Odeme> findByKonaklamaIdWithDetails(@Param("konaklamaId") Integer konaklamaId);
}
