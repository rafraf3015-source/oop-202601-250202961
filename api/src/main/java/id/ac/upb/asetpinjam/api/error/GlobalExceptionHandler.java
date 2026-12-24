package id.ac.upb.asetpinjam.api.error;

import id.ac.upb.asetpinjam.api.aset.AsetSudahAdaException;
import id.ac.upb.asetpinjam.api.aset.AsetTidakDitemukanException;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Satu tempat memetakan exception ke respons HTTP berbentuk KesalahanApi.
 *
 * <p>Pemetaan: AsetTidakDitemukanException -> 404; AsetSudahAdaException -> 409;
 * MethodArgumentNotValidException (validasi @Valid) -> 400 dengan "kesalahan" berisi pesan per field;
 * IllegalArgumentException (mis. dari AsetFactory) -> 400; JSON rusak atau nilai enum salah -> 400.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(AsetTidakDitemukanException.class)
    public ResponseEntity<KesalahanApi> tidakDitemukan(AsetTidakDitemukanException e) {
        return jawab(HttpStatus.NOT_FOUND, e.getMessage(), Map.of());
    }

    @ExceptionHandler(AsetSudahAdaException.class)
    public ResponseEntity<KesalahanApi> sudahAda(AsetSudahAdaException e) {
        return jawab(HttpStatus.CONFLICT, e.getMessage(), Map.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<KesalahanApi> validasiGagal(MethodArgumentNotValidException e) {
        Map<String, String> kesalahan = new LinkedHashMap<>();
        // putIfAbsent: bila satu field melanggar dua aturan, pesan pertama saja yang dipakai.
        e.getBindingResult().getFieldErrors()
                .forEach(f -> kesalahan.putIfAbsent(f.getField(), f.getDefaultMessage()));
        return jawab(HttpStatus.BAD_REQUEST, "Data yang dikirim tidak valid", kesalahan);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<KesalahanApi> aturanDilanggar(IllegalArgumentException e) {
        return jawab(HttpStatus.BAD_REQUEST, e.getMessage(), Map.of());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<KesalahanApi> jsonTidakTerbaca(HttpMessageNotReadableException e) {
        return jawab(HttpStatus.BAD_REQUEST,
                "Badan permintaan bukan JSON yang valid atau ada nilai yang tidak dikenal", Map.of());
    }

    private static ResponseEntity<KesalahanApi> jawab(HttpStatus status, String pesan,
            Map<String, String> kesalahan) {
        return ResponseEntity.status(status).body(new KesalahanApi(status.value(), pesan, kesalahan));
    }
}