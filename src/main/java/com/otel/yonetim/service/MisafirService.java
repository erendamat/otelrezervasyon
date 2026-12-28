package com.otel.yonetim.service;

import com.otel.yonetim.dto.CrudDtos.MisafirRequest;
import com.otel.yonetim.dto.CrudDtos.MisafirResponse;
import com.otel.yonetim.entity.Misafir;
import com.otel.yonetim.exception.ResourceNotFoundException;
import com.otel.yonetim.repository.MisafirRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Locale;

@Service
public class MisafirService {

    private final MisafirRepository repo;

    public MisafirService(MisafirRepository repo) { this.repo = repo; }

    public List<MisafirResponse> findAll() {
        return repo.findAll().stream().map(this::toDto).toList();
    }

    public MisafirResponse findById(Integer id) {
        return toDto(getEntity(id));
    }

    @Transactional
    public MisafirResponse create(MisafirRequest req) {
        Misafir m = new Misafir();
        apply(m, req);
        return toDto(repo.save(m));
    }

    @Transactional
    public MisafirResponse update(Integer id, MisafirRequest req) {
        Misafir m = getEntity(id);
        apply(m, req);
        return toDto(repo.save(m));
    }

    @Transactional
    public void delete(Integer id) {
        repo.delete(getEntity(id));
    }

    public Misafir getEntity(Integer id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Misafir bulunamadı: " + id));
    }

    private void apply(Misafir m, MisafirRequest req) {
        m.setAd(req.ad().trim());
        m.setSoyad(req.soyad().trim());
        m.setTcPasaportNo(req.tcPasaportNo().trim());
        m.setTelefon(req.telefon().trim());
        m.setEposta(req.eposta().trim().toLowerCase(Locale.ROOT));
        m.setDogumTarihi(req.dogumTarihi());
    }

    private MisafirResponse toDto(Misafir m) {
        return new MisafirResponse(
                m.getMisafirId(), m.getAd(), m.getSoyad(),
                m.getTcPasaportNo(), m.getTelefon(), m.getEposta(), m.getDogumTarihi()
        );
    }
}
