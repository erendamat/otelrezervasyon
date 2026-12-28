package com.otel.yonetim.entity;

import com.otel.yonetim.entity.enums.RezervasyonDurum;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "Rezervasyon")
public class Rezervasyon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "rezervasyon_id")
    private Integer rezervasyonId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "misafir_id", nullable = false)
    private Misafir misafir;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "oda_id", nullable = false)
    private Oda oda;

    @Column(name = "giris_tarihi", nullable = false)
    private LocalDate girisTarihi;

    @Column(name = "cikis_tarihi", nullable = false)
    private LocalDate cikisTarihi;

    @Column(name = "kisi_sayisi", nullable = false)
    private Integer kisiSayisi;

    @Enumerated(EnumType.STRING)
    @Column(name = "durum", nullable = false, length = 20)
    private RezervasyonDurum durum = RezervasyonDurum.beklemede;

    @Column(name = "olusturma_tarihi", nullable = false, insertable = false, updatable = false)
    private LocalDateTime olusturmaTarihi;

    public Integer getRezervasyonId() { return rezervasyonId; }
    public void setRezervasyonId(Integer rezervasyonId) { this.rezervasyonId = rezervasyonId; }
    public Misafir getMisafir() { return misafir; }
    public void setMisafir(Misafir misafir) { this.misafir = misafir; }
    public Oda getOda() { return oda; }
    public void setOda(Oda oda) { this.oda = oda; }
    public LocalDate getGirisTarihi() { return girisTarihi; }
    public void setGirisTarihi(LocalDate girisTarihi) { this.girisTarihi = girisTarihi; }
    public LocalDate getCikisTarihi() { return cikisTarihi; }
    public void setCikisTarihi(LocalDate cikisTarihi) { this.cikisTarihi = cikisTarihi; }
    public Integer getKisiSayisi() { return kisiSayisi; }
    public void setKisiSayisi(Integer kisiSayisi) { this.kisiSayisi = kisiSayisi; }
    public RezervasyonDurum getDurum() { return durum; }
    public void setDurum(RezervasyonDurum durum) { this.durum = durum; }
    public LocalDateTime getOlusturmaTarihi() { return olusturmaTarihi; }
    public void setOlusturmaTarihi(LocalDateTime olusturmaTarihi) { this.olusturmaTarihi = olusturmaTarihi; }
}
