package com.otel.yonetim.repository;

import com.otel.yonetim.entity.Personel;
import com.otel.yonetim.entity.enums.PersonelGorev;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PersonelRepository extends JpaRepository<Personel, Integer> {
    List<Personel> findByGorev(PersonelGorev gorev);
    List<Personel> findByAktifMiTrue();
}
