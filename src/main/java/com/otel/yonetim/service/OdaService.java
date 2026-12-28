package com.otel.yonetim.service;

import com.otel.yonetim.dto.CrudDtos.OdaRequest;
import com.otel.yonetim.dto.CrudDtos.OdaResponse;
import com.otel.yonetim.entity.Oda;
import com.otel.yonetim.entity.enums.OdaDurum;
import com.otel.yonetim.exception.BusinessException;
import com.otel.yonetim.exception.ResourceNotFoundException;
import com.otel.yonetim.repository.OdaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class OdaService {

    private final OdaRepository repo;
    private final OdaTipiService odaTipiService;

    public OdaService(OdaRepository repo, OdaTipiService odaTipiService) {
        this.repo = repo;
        this.odaTipiService = odaTipiService;
    }

    public List<OdaResponse> findAll() {
        return repo.findAllWithOdaTipi().stream().map(this::toDto).toList();
    }

    public OdaResponse findById(Integer id) {
        return toDto(getEntity(id));
    }

    @Transactional
    public OdaResponse create(OdaRequest req) {
        if (repo.existsByOdaNo(req.odaNo().trim())) {
            throw new BusinessException("Bu oda numarası zaten mevcut: " + req.odaNo());
        }
        Oda o = new Oda();
        o.setOdaNo(req.odaNo().trim());
        o.setKat(req.kat());
        o.setOdaTipi(odaTipiService.getEntity(req.odaTipiId()));
        o.setDurum(req.durum() != null ? req.durum() : OdaDurum.bos);
        return toDto(repo.save(o));
    }

    @Transactional
    public OdaResponse update(Integer id, OdaRequest req) {
        Oda o = getEntity(id);
        o.setOdaNo(req.odaNo().trim());
        o.setKat(req.kat());
        o.setOdaTipi(odaTipiService.getEntity(req.odaTipiId()));
        if (req.durum() != null) {
            o.setDurum(req.durum());
        }
        return toDto(repo.save(o));
    }

    @Transactional
    public OdaResponse updateDurum(Integer id, OdaDurum durum) {
        Oda o = getEntity(id);
        o.setDurum(durum);
        return toDto(repo.save(o));
    }

    @Transactional
    public void delete(Integer id) {
        repo.delete(getEntity(id));
    }

    public Oda getEntity(Integer id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Oda bulunamadı: " + id));
    }

    private OdaResponse toDto(Oda o) {
        return new OdaResponse(
                o.getOdaId(), o.getOdaNo(), o.getKat(),
                o.getOdaTipi().getOdaTipiId(), o.getOdaTipi().getTipAdi(),
                o.getOdaTipi().getKapasite(), o.getOdaTipi().getTemelFiyat(),
                o.getDurum()
        );
    }
}
