package com.otel.yonetim.exception;

import jakarta.persistence.PersistenceException;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiError> handleNotFound(ResourceNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiError.of(404, "Bulunamadı", ex.getMessage()));
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiError> handleBusiness(BusinessException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiError.of(400, "İş Kuralı Hatası", ex.getMessage()));
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiError> handleBadCredentials(BadCredentialsException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ApiError.of(401, "Giriş Başarısız", "E-posta/kullanıcı adı veya şifre hatalı."));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiError> handleAccessDenied(AccessDeniedException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(ApiError.of(403, "Erişim Engellendi", "Bu işlem için gerekli yetkiniz bulunmuyor."));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        for (FieldError fe : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.put(fe.getField(), fe.getDefaultMessage());
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiError.validation("Lütfen gönderilen alanları kontrol edin.", fieldErrors));
    }

    /**
     * MySQL TRIGGER ve STORED PROCEDURE içindeki SIGNAL SQLSTATE '45000'
     * hatalarını (örn. çakışan rezervasyon, başarısız check-out ROLLBACK)
     * kullanıcı dostu HTTP yanıtına çevirir.
     */
    @ExceptionHandler({DataAccessException.class, PersistenceException.class})
    public ResponseEntity<ApiError> handleDataAccess(Exception ex) {
        SQLException sqlEx = findRootSqlException(ex);
        if (sqlEx != null) {
            String state = sqlEx.getSQLState();
            String msg = sqlEx.getMessage();
            if ("45000".equals(state)) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(ApiError.of(409, "Veritabanı Kural İhlali", msg));
            }
            if ("23000".equals(state)) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(ApiError.of(409, "Bütünlük Kısıtı İhlali",
                                "Bu kayıt başka bir kayıtla ilişkili veya benzersiz alan çakışması oluştu: " + msg));
            }
            if ("HY000".equals(state) && msg != null && msg.toLowerCase(Locale.ROOT).contains("check constraint")) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(ApiError.of(400, "CHECK Kısıtı Hatası", msg));
            }
        }
        String fallback = ex instanceof DataAccessException dae
                ? dae.getMostSpecificCause().getMessage()
                : ex.getMessage();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiError.of(500, "Veritabanı Hatası", fallback));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleGeneric(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiError.of(500, "Sunucu Hatası", ex.getMessage()));
    }

    private SQLException findRootSqlException(Throwable throwable) {
        Throwable current = throwable;
        while (current != null) {
            if (current instanceof SQLException sqlEx) {
                return sqlEx;
            }
            current = current.getCause();
        }
        return null;
    }
}
