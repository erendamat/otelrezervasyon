package com.otel.yonetim.service;

import com.otel.yonetim.dto.CrudDtos.OdemeRequest;
import com.otel.yonetim.dto.CrudDtos.OdemeResponse;
import com.otel.yonetim.entity.Odeme;
import com.otel.yonetim.exception.ResourceNotFoundException;
import com.otel.yonetim.repository.OdemeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class OdemeService {

    private final OdemeRepository repo;
    private final KonaklamaService konaklamaService;

    public OdemeService(OdemeRepository repo, KonaklamaService konaklamaService) {
        this.repo = repo;
        this.konaklamaService = konaklamaService;
    }

    public List<OdemeResponse> findAll(Integer konaklamaId) {
        List<Odeme> list = konaklamaId != null
                ? repo.findByKonaklamaIdWithDetails(konaklamaId)
                : repo.findAllWithDetails();
        return list.stream().map(this::toDto).toList();
    }

    public OdemeResponse findById(Integer id) {
        return toDto(getEntity(id));
    }

    @Transactional
    public OdemeResponse create(OdemeRequest req) {
        Odeme o = new Odeme();
        o.setKonaklama(konaklamaService.getEntity(req.konaklamaId()));
        o.setTutar(req.tutar());
        o.setOdemeTuru(req.odemeTuru());
        o.setOdemeTarihi(req.odemeTarihi() != null ? req.odemeTarihi() : LocalDateTime.now());
        // Not: MySQL AFTER INSERT trigger otomatik olarak IslemLog kaydını yazar!
        return toDto(repo.saveAndFlush(o));
    }

    @Transactional
    public OdemeResponse update(Integer id, OdemeRequest req) {
        Odeme o = getEntity(id);
        o.setKonaklama(konaklamaService.getEntity(req.konaklamaId()));
        o.setTutar(req.tutar());
        o.setOdemeTuru(req.odemeTuru());
        if (req.odemeTarihi() != null) {
            o.setOdemeTarihi(req.odemeTarihi());
        }
        return toDto(repo.saveAndFlush(o));
    }

    @Transactional
    public void delete(Integer id) {
        repo.delete(getEntity(id));
    }

    public Odeme getEntity(Integer id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ödeme bulunamadı: " + id));
    }

    private OdemeResponse toDto(Odeme o) {
        var m = o.getKonaklama().getRezervasyon().getMisafir();
        return new OdemeResponse(
                o.getOdemeId(),
                o.getKonaklama().getKonaklamaId(),
                m.getAd() + " " + m.getSoyad(),
                o.getTutar(),
                o.getOdemeTuru(),
                o.getOdemeTarihi()
        );
    }
}
