package com.otel.yonetim.service;

import com.otel.yonetim.dto.CrudDtos.PersonelRequest;
import com.otel.yonetim.dto.CrudDtos.PersonelResponse;
import com.otel.yonetim.entity.Personel;
import com.otel.yonetim.exception.ResourceNotFoundException;
import com.otel.yonetim.repository.PersonelRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class PersonelService {

    private final PersonelRepository repo;

    public PersonelService(PersonelRepository repo) { this.repo = repo; }

    public List<PersonelResponse> findAll() {
        return repo.findAll().stream().map(this::toDto).toList();
    }

    public PersonelResponse findById(Integer id) {
        return toDto(getEntity(id));
    }

    @Transactional
    public PersonelResponse create(PersonelRequest req) {
        Personel p = new Personel();
        apply(p, req);
        return toDto(repo.save(p));
    }

    @Transactional
    public PersonelResponse update(Integer id, PersonelRequest req) {
        Personel p = getEntity(id);
        apply(p, req);
        return toDto(repo.save(p));
    }

    @Transactional
    public void delete(Integer id) {
        repo.delete(getEntity(id));
    }

    public Personel getEntity(Integer id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Personel bulunamadı: " + id));
    }

    private void apply(Personel p, PersonelRequest req) {
        p.setAd(req.ad().trim());
        p.setSoyad(req.soyad().trim());
        p.setGorev(req.gorev());
        p.setIseGirisTarihi(req.iseGirisTarihi());
        p.setAktifMi(req.aktifMi() != null ? req.aktifMi() : Boolean.TRUE);
    }

    private PersonelResponse toDto(Personel p) {
        return new PersonelResponse(
                p.getPersonelId(), p.getAd(), p.getSoyad(),
                p.getGorev(), p.getIseGirisTarihi(), p.getAktifMi()
        );
    }
}
