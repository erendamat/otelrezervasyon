package com.otel.yonetim.service;

import com.otel.yonetim.dto.CrudDtos.SezonFiyatiRequest;
import com.otel.yonetim.dto.CrudDtos.SezonFiyatiResponse;
import com.otel.yonetim.entity.SezonFiyati;
import com.otel.yonetim.exception.BusinessException;
import com.otel.yonetim.exception.ResourceNotFoundException;
import com.otel.yonetim.repository.SezonFiyatiRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class SezonFiyatiService {

    private final SezonFiyatiRepository repo;
    private final OdaTipiService odaTipiService;

    public SezonFiyatiService(SezonFiyatiRepository repo, OdaTipiService odaTipiService) {
        this.repo = repo;
        this.odaTipiService = odaTipiService;
    }

    public List<SezonFiyatiResponse> findAll() {
        return repo.findAllWithOdaTipi().stream().map(this::toDto).toList();
    }

    public SezonFiyatiResponse findById(Integer id) {
        return toDto(getEntity(id));
    }

    @Transactional
    public SezonFiyatiResponse create(SezonFiyatiRequest req) {
        validateDates(req);
        SezonFiyati s = new SezonFiyati();
        s.setOdaTipi(odaTipiService.getEntity(req.odaTipiId()));
        s.setSezonAdi(req.sezonAdi());
        s.setBaslangicTarihi(req.baslangicTarihi());
        s.setBitisTarihi(req.bitisTarihi());
        s.setGecelikFiyat(req.gecelikFiyat());
        return toDto(repo.save(s));
    }

    @Transactional
    public SezonFiyatiResponse update(Integer id, SezonFiyatiRequest req) {
        validateDates(req);
        SezonFiyati s = getEntity(id);
        s.setOdaTipi(odaTipiService.getEntity(req.odaTipiId()));
        s.setSezonAdi(req.sezonAdi());
        s.setBaslangicTarihi(req.baslangicTarihi());
        s.setBitisTarihi(req.bitisTarihi());
        s.setGecelikFiyat(req.gecelikFiyat());
        return toDto(repo.save(s));
    }

    @Transactional
    public void delete(Integer id) {
        repo.delete(getEntity(id));
    }

    public SezonFiyati getEntity(Integer id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sezon fiyatı bulunamadı: " + id));
    }

    private void validateDates(SezonFiyatiRequest req) {
        if (req.bitisTarihi().isBefore(req.baslangicTarihi())) {
            throw new BusinessException("Bitiş tarihi başlangıç tarihinden önce olamaz.");
        }
    }

    private SezonFiyatiResponse toDto(SezonFiyati s) {
        return new SezonFiyatiResponse(
                s.getSezonFiyatiId(), s.getOdaTipi().getOdaTipiId(), s.getOdaTipi().getTipAdi(),
                s.getSezonAdi(), s.getBaslangicTarihi(), s.getBitisTarihi(), s.getGecelikFiyat()
        );
    }
}
