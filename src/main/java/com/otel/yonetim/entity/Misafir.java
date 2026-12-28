package com.otel.yonetim.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "Misafir")
public class Misafir {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "misafir_id")
    private Integer misafirId;

    @Column(name = "ad", nullable = false, length = 50)
    private String ad;

    @Column(name = "soyad", nullable = false, length = 50)
    private String soyad;

    @Column(name = "tc_pasaport_no", nullable = false, unique = true, length = 20)
    private String tcPasaportNo;

    @Column(name = "telefon", nullable = false, length = 20)
    private String telefon;

    @Column(name = "eposta", nullable = false, unique = true, length = 100)
    private String eposta;

    @Column(name = "dogum_tarihi", nullable = false)
    private LocalDate dogumTarihi;

    public Integer getMisafirId() { return misafirId; }
    public void setMisafirId(Integer misafirId) { this.misafirId = misafirId; }
    public String getAd() { return ad; }
    public void setAd(String ad) { this.ad = ad; }
    public String getSoyad() { return soyad; }
    public void setSoyad(String soyad) { this.soyad = soyad; }
    public String getTcPasaportNo() { return tcPasaportNo; }
    public void setTcPasaportNo(String tcPasaportNo) { this.tcPasaportNo = tcPasaportNo; }
    public String getTelefon() { return telefon; }
    public void setTelefon(String telefon) { this.telefon = telefon; }
    public String getEposta() { return eposta; }
    public void setEposta(String eposta) { this.eposta = eposta; }
    public LocalDate getDogumTarihi() { return dogumTarihi; }
    public void setDogumTarihi(LocalDate dogumTarihi) { this.dogumTarihi = dogumTarihi; }
}
