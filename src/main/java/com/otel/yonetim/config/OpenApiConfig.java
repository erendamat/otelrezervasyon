package com.otel.yonetim.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    public static final String BEARER_SCHEME = "BearerJWT";

    @Bean
    public OpenAPI hotelOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Otel Rezervasyon ve Konaklama Yönetim Sistemi API")
                        .version("1.0.0")
                        .description("""
                                Üniversite Veritabanı Yönetim Sistemleri (VTYS) projesi REST API dokümantasyonu.
                                - JWT tabanlı kimlik doğrulama ve rol bazlı yetkilendirme (`misafir`, `resepsiyon`, `yonetici`)
                                - 13 adet 3NF tablo için tam CRUD uç noktaları
                                - Doğrudan MySQL Stored Procedure ve View çağrıları
                                - Atomik Transaction & ROLLBACK destekli Check-out API
                                """)
                        .contact(new Contact().name("VTYS Proje Ekibi")))
                .addSecurityItem(new SecurityRequirement().addList(BEARER_SCHEME))
                .components(new Components()
                        .addSecuritySchemes(BEARER_SCHEME, new SecurityScheme()
                                .name(BEARER_SCHEME)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("`/api/auth/login` cevabındaki `token` değerini yapıştırın.")));
    }
}
