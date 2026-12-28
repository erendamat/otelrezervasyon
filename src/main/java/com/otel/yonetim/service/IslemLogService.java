package com.otel.yonetim.service;

import com.otel.yonetim.dto.CrudDtos.IslemLogResponse;
import com.otel.yonetim.entity.IslemLog;
import com.otel.yonetim.repository.IslemLogRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class IslemLogService {

    private final IslemLogRepository repo;

    public IslemLogService(IslemLogRepository repo) { this.repo = repo; }

    public List<IslemLogResponse> findLatest(String tabloAdi, int limit) {
        int safeLimit = Math.min(Math.max(limit, 1), 200);
        List<IslemLog> list = (tabloAdi != null && !tabloAdi.isBlank())
                ? repo.findByTabloAdiOrderByIslemZamaniDesc(tabloAdi.trim(), PageRequest.of(0, safeLimit))
                : repo.findAllByOrderByIslemZamaniDesc(PageRequest.of(0, safeLimit));
        return list.stream()
                .map(l -> new IslemLogResponse(l.getLogId(), l.getTabloAdi(), l.getIslemTipi(),
                        l.getKayitId(), l.getIslemZamani(), l.getDetay()))
                .toList();
    }
}
