package id.ac.upb.asetpinjam.api.error;

import id.ac.upb.asetpinjam.api.aset.AsetTidakDitemukanException;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Minggu 12-13: satu tempat memetakan exception ke respons HTTP berbentuk KesalahanApi.
 *
 * <p>Minggu 12: AsetTidakDitemukanException -> 404.
 * Minggu 13 akan menambah: AsetSudahAdaException -> 409, validasi @Valid -> 400,
 * dan IllegalArgumentException -> 400.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(AsetTidakDitemukanException.class)
    public ResponseEntity<KesalahanApi> tidakDitemukan(AsetTidakDitemukanException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new KesalahanApi(HttpStatus.NOT_FOUND.value(), e.getMessage(), Map.of()));
    }
}