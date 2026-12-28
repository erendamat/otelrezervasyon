package com.otel.yonetim.service;

import com.otel.yonetim.dto.ReportDtos.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import java.sql.CallableStatement;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * MySQL Stored Procedure ve View'larını doğrudan JDBC üzerinden çağıran servis.
 */
@Service
public class DatabaseProcedureService {

    private final JdbcTemplate jdbcTemplate;

    public DatabaseProcedureService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // 1. SP: sp_bos_odalari_getir
    public List<BosOdaDto> getBosOdalar(LocalDate girisTarihi, LocalDate cikisTarihi, Integer odaTipiId) {
        return jdbcTemplate.query(
                "CALL sp_bos_odalari_getir(?, ?, ?)",
                ps -> {
                    ps.setDate(1, Date.valueOf(girisTarihi));
                    ps.setDate(2, Date.valueOf(cikisTarihi));
                    if (odaTipiId == null) {
                        ps.setNull(3, Types.INTEGER);
                    } else {
                        ps.setInt(3, odaTipiId);
                    }
                },
                (rs, rowNum) -> new BosOdaDto(
                        rs.getInt("oda_id"),
                        rs.getString("oda_no"),
                        rs.getInt("kat"),
                        rs.getInt("oda_tipi_id"),
                        rs.getString("tip_adi"),
                        rs.getInt("kapasite"),
                        rs.getBigDecimal("temel_fiyat"),
                        rs.getString("durum"),
                        rs.getInt("gece_sayisi"),
                        rs.getBigDecimal("tahmini_toplam_tutar")
                )
        );
    }

    // 2. SP: sp_konaklama_tutar_hesapla (OUT parametreleri + SELECT sonucu)
    public KonaklamaTutarDto hesaplaKonaklamaTutari(Integer konaklamaId) {
        return jdbcTemplate.execute(conn -> {
            CallableStatement cs = conn.prepareCall("{call sp_konaklama_tutar_hesapla(?, ?, ?, ?, ?, ?)}");
            cs.setInt(1, konaklamaId);
            cs.registerOutParameter(2, Types.DECIMAL);
            cs.registerOutParameter(3, Types.DECIMAL);
            cs.registerOutParameter(4, Types.DECIMAL);
            cs.registerOutParameter(5, Types.DECIMAL);
            cs.registerOutParameter(6, Types.DECIMAL);
            return cs;
        }, (CallableStatement cs) -> {
            boolean hasResult = cs.execute();
            LocalDate giris = null;
            LocalDate cikis = null;
            Integer gece = 0;
            if (hasResult) {
                try (ResultSet rs = cs.getResultSet()) {
                    if (rs.next()) {
                        giris = toLocalDate(rs.getDate("giris_tarihi"));
                        cikis = toLocalDate(rs.getDate("cikis_tarihi"));
                        gece = rs.getInt("gece_sayisi");
                    }
                }
            }
            return new KonaklamaTutarDto(
                    konaklamaId,
                    giris,
                    cikis,
                    gece,
                    cs.getBigDecimal(2),
                    cs.getBigDecimal(3),
                    cs.getBigDecimal(4),
                    cs.getBigDecimal(5),
                    cs.getBigDecimal(6)
            );
        });
    }

    // 3. SP: sp_aylik_doluluk_ve_gelir_raporu
    public AylikRaporDto getAylikRapor(int yil, int ay) {
        return jdbcTemplate.queryForObject(
                "CALL sp_aylik_doluluk_ve_gelir_raporu(?, ?)",
                (rs, rowNum) -> new AylikRaporDto(
                        rs.getInt("yil"),
                        rs.getInt("ay"),
                        toLocalDate(rs.getDate("donem_baslangic")),
                        toLocalDate(rs.getDate("donem_bitis")),
                        rs.getInt("toplam_oda_sayisi"),
                        rs.getInt("ayin_gun_sayisi"),
                        rs.getInt("maksimum_oda_gece"),
                        rs.getInt("dolu_oda_gece"),
                        rs.getBigDecimal("doluluk_orani_yuzde"),
                        rs.getInt("rezervasyon_sayisi"),
                        rs.getInt("iptal_sayisi"),
                        rs.getInt("konaklama_sayisi"),
                        rs.getBigDecimal("ek_hizmet_geliri"),
                        rs.getBigDecimal("nakit_odeme_geliri"),
                        rs.getBigDecimal("kart_odeme_geliri"),
                        rs.getBigDecimal("toplam_tahsilat_geliri")
                ),
                yil, ay
        );
    }

    // 4. SP (Transaction & ROLLBACK): sp_checkout_yap
    public CheckoutResultDto checkoutYap(CheckoutRequest request, Integer cikisPersonelId) {
        return jdbcTemplate.queryForObject(
                "CALL sp_checkout_yap(?, ?, ?, ?)",
                (rs, rowNum) -> new CheckoutResultDto(
                        rs.getInt("konaklama_id"),
                        rs.getString("islem_durumu"),
                        rs.getBigDecimal("toplam_tutar"),
                        rs.getBigDecimal("yeni_odenen_toplam"),
                        rs.getString("odeme_turu")
                ),
                request.konaklamaId(),
                cikisPersonelId,
                request.odemeTutari(),
                request.odemeTuru()
        );
    }

    // 5. VIEW: vw_bugun_giris_cikis
    public List<BugunGirisCikisDto> getBugunGirisCikis() {
        return jdbcTemplate.query(
                "SELECT * FROM vw_bugun_giris_cikis ORDER BY islem_turu, oda_no",
                (rs, rowNum) -> new BugunGirisCikisDto(
                        rs.getString("islem_turu"),
                        rs.getInt("rezervasyon_id"),
                        (Integer) rs.getObject("konaklama_id"),
                        rs.getInt("misafir_id"),
                        rs.getString("misafir_ad_soyad"),
                        rs.getString("telefon"),
                        rs.getString("eposta"),
                        rs.getInt("oda_id"),
                        rs.getString("oda_no"),
                        rs.getString("oda_tipi"),
                        rs.getString("oda_durumu"),
                        toLocalDate(rs.getDate("giris_tarihi")),
                        toLocalDate(rs.getDate("cikis_tarihi")),
                        rs.getInt("kisi_sayisi"),
                        rs.getString("rezervasyon_durumu"),
                        toLocalDateTime(rs.getTimestamp("gercek_giris_zamani")),
                        toLocalDateTime(rs.getTimestamp("gercek_cikis_zamani"))
                )
        );
    }

    // 6. VIEW: vw_oda_durum_ve_son_temizlik
    public List<OdaDurumTemizlikDto> getOdaDurumVeSonTemizlik() {
        return jdbcTemplate.query(
                "SELECT * FROM vw_oda_durum_ve_son_temizlik ORDER BY kat, oda_no",
                (rs, rowNum) -> new OdaDurumTemizlikDto(
                        rs.getInt("oda_id"),
                        rs.getString("oda_no"),
                        rs.getInt("kat"),
                        rs.getString("oda_tipi"),
                        rs.getInt("kapasite"),
                        rs.getBigDecimal("temel_fiyat"),
                        rs.getString("oda_durumu"),
                        (Integer) rs.getObject("son_temizlik_id"),
                        toLocalDateTime(rs.getTimestamp("son_temizlik_tarihi")),
                        rs.getString("son_temizlik_durumu"),
                        rs.getString("temizleyen_personel"),
                        rs.getString("son_temizlik_notu")
                )
        );
    }

    // 7. VIEW: vw_aktif_konaklamalar
    public List<AktifKonaklamaDto> getAktifKonaklamalar() {
        return jdbcTemplate.query(
                "SELECT * FROM vw_aktif_konaklamalar ORDER BY oda_no",
                (rs, rowNum) -> new AktifKonaklamaDto(
                        rs.getInt("konaklama_id"),
                        rs.getInt("rezervasyon_id"),
                        rs.getInt("oda_id"),
                        rs.getString("oda_no"),
                        rs.getString("oda_tipi"),
                        rs.getInt("misafir_id"),
                        rs.getString("misafir_ad_soyad"),
                        rs.getString("telefon"),
                        toLocalDate(rs.getDate("giris_tarihi")),
                        toLocalDate(rs.getDate("cikis_tarihi")),
                        toLocalDateTime(rs.getTimestamp("gercek_giris_zamani")),
                        rs.getString("check_in_personel"),
                        rs.getBigDecimal("ek_hizmet_toplami"),
                        rs.getBigDecimal("odenen_toplam")
                )
        );
    }

    private LocalDate toLocalDate(Date d) {
        return d != null ? d.toLocalDate() : null;
    }

    private LocalDateTime toLocalDateTime(Timestamp ts) {
        return ts != null ? ts.toLocalDateTime() : null;
    }
}
