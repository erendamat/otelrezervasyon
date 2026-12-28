package com.otel.yonetim.repository;

import com.otel.yonetim.entity.IslemLog;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface IslemLogRepository extends JpaRepository<IslemLog, Long> {
    List<IslemLog> findByTabloAdiOrderByIslemZamaniDesc(String tabloAdi, Pageable pageable);
    List<IslemLog> findAllByOrderByIslemZamaniDesc(Pageable pageable);
}
