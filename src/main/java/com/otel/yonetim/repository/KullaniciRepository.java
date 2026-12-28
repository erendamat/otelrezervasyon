package com.otel.yonetim.repository;

import com.otel.yonetim.entity.Kullanici;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface KullaniciRepository extends JpaRepository<Kullanici, Integer> {
    Optional<Kullanici> findByEposta(String eposta);
    Optional<Kullanici> findByKullaniciAdi(String kullaniciAdi);
    boolean existsByEposta(String eposta);
    boolean existsByKullaniciAdi(String kullaniciAdi);

    @Query("SELECT k FROM Kullanici k LEFT JOIN FETCH k.misafir LEFT JOIN FETCH k.personel WHERE k.eposta = :id OR k.kullaniciAdi = :id")
    Optional<Kullanici> findByEpostaOrKullaniciAdiWithDetails(@Param("id") String identifier);
}
