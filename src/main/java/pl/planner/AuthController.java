package pl.planner;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
@CrossOrigin                  // pozwala frontowi z innego adresu łączyć się z backendem
@RestController
@RequestMapping("/api")

public class AuthController {
    @Autowired
    private JdbcTemplate jdbc;      // wysyłanie SQL do bazy

    @Autowired
    private JwtService jwt;

    private final BCryptPasswordEncoder bcrypt = new BCryptPasswordEncoder(12);

    // GET /api/ping - sprawdza, czy backend żyje (nie używa bazy)
    @GetMapping("/ping")
    public String ping() {
        return "backend dziala";
    }
    // POST /api/rejestracja - tworzy konto i zwraca token
    @PostMapping("/rejestracja")
    public Map<String, String> rejestracja(@RequestBody Map<String, String> dane) {
        String imie = dane.get("imie");
        String nazwisko = dane.get("nazwisko");
        String email = dane.get("email");
        String haslo = dane.get("haslo");

        // 1. sprawdzamy dane
        if (imie == null || nazwisko == null || email == null || haslo == null || haslo.length() < 8) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Podaj imie, nazwisko, email i haslo (min. 8 znakow)");
        }
        email = email.trim().toLowerCase();

        // 2. czy taki e-mail już jest?
        int czyJest = jdbc.queryForObject("SELECT COUNT(*) FROM \"UŻYTKOWNIK\" WHERE EMAIL = ?", Integer.class, email);
        if (czyJest > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Taki email juz istnieje");
        }

        // 3. nowy numer z sekwencji i hash hasła (do bazy trafia TYLKO hash)
        String id = jdbc.queryForObject("SELECT TO_CHAR(SEQ_UZYTKOWNIK.NEXTVAL) FROM DUAL", String.class);
        String hash = bcrypt.encode(haslo);

        // 4. zapis w bazie
        jdbc.update("INSERT INTO \"UŻYTKOWNIK\" (\"ID_UŻYTKOWNIK\", IMIE, NAZWISKO, EMAIL, HASLO_HASH) "
                + "VALUES (?, ?, ?, ?, ?)", id, imie, nazwisko, email, hash);

        return Map.of("token", jwt.stworzToken(id));
    }

    // POST /api/logowanie - sprawdza hasło i zwraca token
    @PostMapping("/logowanie")
    public Map<String, String> logowanie(@RequestBody Map<String, String> dane) {
        String email = dane.get("email");
        String haslo = dane.get("haslo");
        if (email == null || haslo == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Podaj email i haslo");
        }

        // szukamy użytkownika po e-mailu
        List<Map<String, Object>> wynik = jdbc.queryForList(
                "SELECT \"ID_UŻYTKOWNIK\" AS ID, HASLO_HASH AS HASLO FROM \"UŻYTKOWNIK\" WHERE EMAIL = ?",
                email.trim().toLowerCase());

        // nie ma takiego użytkownika albo hasło nie pasuje do hasha z bazy => 401
        if (wynik.isEmpty() || !bcrypt.matches(haslo, (String) wynik.get(0).get("HASLO"))) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Zly email lub haslo");
        }

        String id = (String) wynik.get(0).get("ID");
        return Map.of("token", jwt.stworzToken(id));
    }

    // GET /api/ja - endpoint chroniony tokenem
    @GetMapping("/zwracanie")
    public Map<String, Object> zwracanie(@RequestHeader(value = "Authorization", required = false) String naglowek) {
        String id = jwt.pobierzId(naglowek);        // bez ważnego tokena leci błąd 401
        return jdbc.queryForMap("SELECT \"ID_UŻYTKOWNIK\" AS ID, IMIE, NAZWISKO, EMAIL "
                + "FROM \"UŻYTKOWNIK\" WHERE \"ID_UŻYTKOWNIK\" = ?", id);
    }
}
