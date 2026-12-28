package com.otel.yonetim.service;

import com.otel.yonetim.dto.CrudDtos.RezervasyonRequest;
import com.otel.yonetim.dto.CrudDtos.RezervasyonResponse;
import com.otel.yonetim.entity.Rezervasyon;
import com.otel.yonetim.entity.enums.RezervasyonDurum;
import com.otel.yonetim.exception.BusinessException;
import com.otel.yonetim.exception.ResourceNotFoundException;
import com.otel.yonetim.repository.RezervasyonRepository;
import com.otel.yonetim.security.CustomUserDetails;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class RezervasyonService {

    private final RezervasyonRepository repo;
    private final MisafirService misafirService;
    private final OdaService odaService;

    public RezervasyonService(RezervasyonRepository repo, MisafirService misafirService, OdaService odaService) {
        this.repo = repo;
        this.misafirService = misafirService;
        this.odaService = odaService;
    }

    public List<RezervasyonResponse> findAll(CustomUserDetails user) {
        if ("misafir".equals(user.getRol())) {
            return repo.findByMisafirIdWithDetails(user.getMisafirId()).stream().map(this::toDto).toList();
        }
        return repo.findAllWithDetails().stream().map(this::toDto).toList();
    }

    public List<RezervasyonResponse> findMine(CustomUserDetails user) {
        if (user.getMisafirId() == null) {
            throw new BusinessException("Bu kullanıcıya bağlı bir misafir kaydı bulunmuyor.");
        }
        return repo.findByMisafirIdWithDetails(user.getMisafirId()).stream().map(this::toDto).toList();
    }

    public RezervasyonResponse findById(Integer id, CustomUserDetails user) {
        Rezervasyon r = getEntity(id);
        checkOwnership(r, user);
        return toDto(r);
    }

    @Transactional
    public RezervasyonResponse create(RezervasyonRequest req, CustomUserDetails user) {
        Integer misafirId = "misafir".equals(user.getRol()) ? user.getMisafirId() : req.misafirId();
        if (misafirId == null) {
            throw new BusinessException("misafirId zorunludur.");
        }
        if (!req.cikisTarihi().isAfter(req.girisTarihi())) {
            throw new BusinessException("Çıkış tarihi giriş tarihinden sonra olmalıdır.");
        }

        Rezervasyon r = new Rezervasyon();
        r.setMisafir(misafirService.getEntity(misafirId));
        r.setOda(odaService.getEntity(req.odaId()));
        r.setGirisTarihi(req.girisTarihi());
        r.setCikisTarihi(req.cikisTarihi());
        r.setKisiSayisi(req.kisiSayisi());
        r.setDurum("misafir".equals(user.getRol()) || req.durum() == null
                ? RezervasyonDurum.onayli
                : req.durum());

        // Çakışma, aktif konaklama, oda durumu ('dolu'/'bakimda') ve kapasite kontrolleri
        // MySQL BEFORE INSERT trigger (trg_rezervasyon_cakisma_insert) ile veritabanı seviyesinde zorlanır.
        // Trigger'ın fırlattığı SQLSTATE '45000' hatası GlobalExceptionHandler tarafından HTTP 409'a çevrilir.
        return toDto(repo.saveAndFlush(r));
    }

    @Transactional
    public RezervasyonResponse update(Integer id, RezervasyonRequest req, CustomUserDetails user) {
        Rezervasyon r = getEntity(id);
        checkOwnership(r, user);
        if (!req.cikisTarihi().isAfter(req.girisTarihi())) {
            throw new BusinessException("Çıkış tarihi giriş tarihinden sonra olmalıdır.");
        }
        if (!"misafir".equals(user.getRol()) && req.misafirId() != null) {
            r.setMisafir(misafirService.getEntity(req.misafirId()));
        }
        r.setOda(odaService.getEntity(req.odaId()));
        r.setGirisTarihi(req.girisTarihi());
        r.setCikisTarihi(req.cikisTarihi());
        r.setKisiSayisi(req.kisiSayisi());
        if (req.durum() != null) {
            r.setDurum(req.durum());
        }
        // BEFORE UPDATE trigger (trg_rezervasyon_cakisma_update) ihlalleri HTTP 409 olarak döner.
        return toDto(repo.saveAndFlush(r));
    }

    @Transactional
    public RezervasyonResponse cancel(Integer id, CustomUserDetails user) {
        Rezervasyon r = getEntity(id);
        checkOwnership(r, user);
        if (r.getDurum() == RezervasyonDurum.tamamlandi) {
            throw new BusinessException("Tamamlanmış rezervasyon iptal edilemez.");
        }
        r.setDurum(RezervasyonDurum.iptal);
        return toDto(repo.saveAndFlush(r));
    }

    @Transactional
    public void delete(Integer id) {
        repo.delete(getEntity(id));
    }

    public Rezervasyon getEntity(Integer id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rezervasyon bulunamadı: " + id));
    }

    private void checkOwnership(Rezervasyon r, CustomUserDetails user) {
        if ("misafir".equals(user.getRol()) && !r.getMisafir().getMisafirId().equals(user.getMisafirId())) {
            throw new AccessDeniedException("Yalnızca kendi rezervasyonlarınıza erişebilirsiniz.");
        }
    }

    private RezervasyonResponse toDto(Rezervasyon r) {
        return new RezervasyonResponse(
                r.getRezervasyonId(),
                r.getMisafir().getMisafirId(),
                r.getMisafir().getAd() + " " + r.getMisafir().getSoyad(),
                r.getOda().getOdaId(),
                r.getOda().getOdaNo(),
                r.getOda().getOdaTipi().getTipAdi(),
                r.getGirisTarihi(),
                r.getCikisTarihi(),
                r.getKisiSayisi(),
                r.getDurum(),
                r.getOlusturmaTarihi()
        );
    }
}
