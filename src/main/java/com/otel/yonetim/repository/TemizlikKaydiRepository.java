package com.otel.yonetim.repository;

import com.otel.yonetim.entity.TemizlikKaydi;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface TemizlikKaydiRepository extends JpaRepository<TemizlikKaydi, Integer> {
    @Query("SELECT t FROM TemizlikKaydi t JOIN FETCH t.oda JOIN FETCH t.personel ORDER BY t.temizlikTarihi DESC")
    List<TemizlikKaydi> findAllWithDetails();

    @Query("SELECT t FROM TemizlikKaydi t JOIN FETCH t.oda JOIN FETCH t.personel WHERE t.oda.odaId = :odaId ORDER BY t.temizlikTarihi DESC")
    List<TemizlikKaydi> findByOdaIdWithDetails(@Param("odaId") Integer odaId);
}
