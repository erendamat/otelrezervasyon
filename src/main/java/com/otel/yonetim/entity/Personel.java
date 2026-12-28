package com.otel.yonetim.entity;

import com.otel.yonetim.entity.enums.PersonelGorev;
import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "Personel")
public class Personel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "personel_id")
    private Integer personelId;

    @Column(name = "ad", nullable = false, length = 50)
    private String ad;

    @Column(name = "soyad", nullable = false, length = 50)
    private String soyad;

    @Enumerated(EnumType.STRING)
    @Column(name = "gorev", nullable = false, length = 20)
    private PersonelGorev gorev;

    @Column(name = "ise_giris_tarihi", nullable = false)
    private LocalDate iseGirisTarihi;

    @Column(name = "aktif_mi", nullable = false)
    private Boolean aktifMi = true;

    public Integer getPersonelId() { return personelId; }
    public void setPersonelId(Integer personelId) { this.personelId = personelId; }
    public String getAd() { return ad; }
    public void setAd(String ad) { this.ad = ad; }
    public String getSoyad() { return soyad; }
    public void setSoyad(String soyad) { this.soyad = soyad; }
    public PersonelGorev getGorev() { return gorev; }
    public void setGorev(PersonelGorev gorev) { this.gorev = gorev; }
    public LocalDate getIseGirisTarihi() { return iseGirisTarihi; }
    public void setIseGirisTarihi(LocalDate iseGirisTarihi) { this.iseGirisTarihi = iseGirisTarihi; }
    public Boolean getAktifMi() { return aktifMi; }
    public void setAktifMi(Boolean aktifMi) { this.aktifMi = aktifMi; }
}
