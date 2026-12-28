package com.otel.yonetim.repository;

import com.otel.yonetim.entity.EkHizmet;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface EkHizmetRepository extends JpaRepository<EkHizmet, Integer> {
    Optional<EkHizmet> findByHizmetAdi(String hizmetAdi);
    boolean existsByHizmetAdi(String hizmetAdi);
}
