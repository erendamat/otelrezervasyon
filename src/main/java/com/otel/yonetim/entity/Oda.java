package com.otel.yonetim.entity;

import com.otel.yonetim.entity.enums.OdaDurum;
import jakarta.persistence.*;

@Entity
@Table(name = "Oda")
public class Oda {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "oda_id")
    private Integer odaId;

    @Column(name = "oda_no", nullable = false, unique = true, length = 10)
    private String odaNo;

    @Column(name = "kat", nullable = false)
    private Integer kat;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "oda_tipi_id", nullable = false)
    private OdaTipi odaTipi;

    @Enumerated(EnumType.STRING)
    @Column(name = "durum", nullable = false, length = 20)
    private OdaDurum durum = OdaDurum.bos;

    public Integer getOdaId() { return odaId; }
    public void setOdaId(Integer odaId) { this.odaId = odaId; }
    public String getOdaNo() { return odaNo; }
    public void setOdaNo(String odaNo) { this.odaNo = odaNo; }
    public Integer getKat() { return kat; }
    public void setKat(Integer kat) { this.kat = kat; }
    public OdaTipi getOdaTipi() { return odaTipi; }
    public void setOdaTipi(OdaTipi odaTipi) { this.odaTipi = odaTipi; }
    public OdaDurum getDurum() { return durum; }
    public void setDurum(OdaDurum durum) { this.durum = durum; }
}
