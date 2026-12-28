package com.otel.yonetim.entity;

import com.otel.yonetim.entity.enums.IslemTipi;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "IslemLog")
public class IslemLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "log_id")
    private Long logId;

    @Column(name = "tablo_adi", nullable = false, length = 50)
    private String tabloAdi;

    @Enumerated(EnumType.STRING)
    @Column(name = "islem_tipi", nullable = false, length = 10)
    private IslemTipi islemTipi;

    @Column(name = "kayit_id", nullable = false)
    private Integer kayitId;

    @Column(name = "islem_zamani", nullable = false, insertable = false, updatable = false)
    private LocalDateTime islemZamani;

    @Column(name = "detay", nullable = false, columnDefinition = "TEXT")
    private String detay;

    public Long getLogId() { return logId; }
    public void setLogId(Long logId) { this.logId = logId; }
    public String getTabloAdi() { return tabloAdi; }
    public void setTabloAdi(String tabloAdi) { this.tabloAdi = tabloAdi; }
    public IslemTipi getIslemTipi() { return islemTipi; }
    public void setIslemTipi(IslemTipi islemTipi) { this.islemTipi = islemTipi; }
    public Integer getKayitId() { return kayitId; }
    public void setKayitId(Integer kayitId) { this.kayitId = kayitId; }
    public LocalDateTime getIslemZamani() { return islemZamani; }
    public void setIslemZamani(LocalDateTime islemZamani) { this.islemZamani = islemZamani; }
    public String getDetay() { return detay; }
    public void setDetay(String detay) { this.detay = detay; }
}
