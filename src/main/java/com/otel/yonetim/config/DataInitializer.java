package com.otel.yonetim.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 06_sample_data.sql içindeki şablon BCrypt hash'i, ilk uygulama açılışında
 * gerçek BCrypt hash'i ("Password123!") ile günceller.
 */
@Component
public class DataInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);
    private static final String PLACEHOLDER_HASH = "$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5E2p8S8v5M3f6J9K1L2M3N4O5P6Q7";

    private final JdbcTemplate jdbcTemplate;
    private final PasswordEncoder passwordEncoder;
    private final boolean enabled;
    private final String defaultPassword;

    public DataInitializer(
            JdbcTemplate jdbcTemplate,
            PasswordEncoder passwordEncoder,
            @Value("${app.demo.reset-placeholder-password:true}") boolean enabled,
            @Value("${app.demo.default-password:Password123!}") String defaultPassword
    ) {
        this.jdbcTemplate = jdbcTemplate;
        this.passwordEncoder = passwordEncoder;
        this.enabled = enabled;
        this.defaultPassword = defaultPassword;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!enabled) {
            return;
        }
        try {
            Integer count = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM Kullanici WHERE sifre_hash = ?",
                    Integer.class,
                    PLACEHOLDER_HASH
            );
            if (count != null && count > 0) {
                String realHash = passwordEncoder.encode(defaultPassword);
                int updated = jdbcTemplate.update(
                        "UPDATE Kullanici SET sifre_hash = ? WHERE sifre_hash = ?",
                        realHash,
                        PLACEHOLDER_HASH
                );
                log.info("Demo kullanıcı şifreleri gerçek BCrypt hash ile güncellendi ({} hesap, varsayılan şifre: {}).",
                        updated, defaultPassword);
            }
        } catch (Exception ex) {
            log.warn("DataInitializer kontrolü atlandı: {}", ex.getMessage());
        }
    }
}
