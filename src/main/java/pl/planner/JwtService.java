package pl.planner;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
@Component          // <- TO MÓWI SPRINGOWI: "utwórz taki obiekt i podawaj go tam, gdzie jest potrzebny"

public class JwtService {
    @Value("${jwt.secret}")     // wartość z application.properties
    private String secret;

    @Value("${jwt.minuty}")
    private long minuty;

    private SecretKey klucz() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }
    public String stworzToken(String idUzytkownika) {
        long teraz = System.currentTimeMillis();
        return Jwts.builder()
                .subject(idUzytkownika)                              // czyj to token
                .issuedAt(new Date(teraz))                           // kiedy wydany
                .expiration(new Date(teraz + minuty * 60 * 1000))    // kiedy wygasa
                .signWith(klucz())                                   // podpis
                .compact();
    }

    public String pobierzId(String naglowek) {
        if (naglowek == null || !naglowek.startsWith("Bearer ")) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Brak tokena");
        }
        try {
            String token = naglowek.substring(7);    // ucinamy "Bearer "
            return Jwts.parser().verifyWith(klucz()).build()
                    .parseSignedClaims(token).getPayload().getSubject();
        } catch (JwtException | IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Zly lub wygasniety token");
        }
    }
}
