package com.otel.yonetim.service;

import com.otel.yonetim.dto.CrudDtos.OdaTipiRequest;
import com.otel.yonetim.dto.CrudDtos.OdaTipiResponse;
import com.otel.yonetim.entity.OdaTipi;
import com.otel.yonetim.exception.BusinessException;
import com.otel.yonetim.exception.ResourceNotFoundException;
import com.otel.yonetim.repository.OdaTipiRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class OdaTipiService {

    private final OdaTipiRepository repo;

    public OdaTipiService(OdaTipiRepository repo) { this.repo = repo; }

    public List<OdaTipiResponse> findAll() {
        return repo.findAll().stream().map(this::toDto).toList();
    }

    public OdaTipiResponse findById(Integer id) {
        return toDto(getEntity(id));
    }

    @Transactional
    public OdaTipiResponse create(OdaTipiRequest req) {
        if (repo.existsByTipAdi(req.tipAdi().trim())) {
            throw new BusinessException("Bu oda tipi adı zaten mevcut.");
        }
        OdaTipi e = new OdaTipi();
        e.setTipAdi(req.tipAdi().trim());
        e.setKapasite(req.kapasite());
        e.setAciklama(req.aciklama());
        e.setTemelFiyat(req.temelFiyat());
        return toDto(repo.save(e));
    }

    @Transactional
    public OdaTipiResponse update(Integer id, OdaTipiRequest req) {
        OdaTipi e = getEntity(id);
        e.setTipAdi(req.tipAdi().trim());
        e.setKapasite(req.kapasite());
        e.setAciklama(req.aciklama());
        e.setTemelFiyat(req.temelFiyat());
        return toDto(repo.save(e));
    }

    @Transactional
    public void delete(Integer id) {
        repo.delete(getEntity(id));
    }

    public OdaTipi getEntity(Integer id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Oda tipi bulunamadı: " + id));
    }

    private OdaTipiResponse toDto(OdaTipi e) {
        return new OdaTipiResponse(e.getOdaTipiId(), e.getTipAdi(), e.getKapasite(), e.getAciklama(), e.getTemelFiyat());
    }
}
