package pl.planner;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

@CrossOrigin
@RestController
@RequestMapping("/api/zadania")

public class ZadaniaController {
    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private JwtService jwt;

    // sprawdza dane zadania i zamienia puste pola na "" (Oracle traktuje "" jak brak wartości)
    private void sprawdz(Zadanie z) {
        if (z.nazwa == null || z.nazwa.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nazwa jest wymagana");
        }
        // termin jest wymagany
        if (z.termin == null || z.termin.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Termin jest wymagany");
        }
        // termin musi mieć format "2026-12-11 08:00"; w przeciwnym razie błąd 400 zamiast 500 z bazy
        try {
            LocalDateTime.parse(z.termin, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        } catch (DateTimeParseException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Zly format terminu. Poprawnie: 2026-12-11 08:00");
        }
        if (z.opis == null) {
            z.opis = "";
        }
    }

    // jeśli baza nie zmieniła żadnego wiersza, to takiego zadania nie ma (albo nie jest Twoje)
    private void sprawdzCzyZnaleziono(int czyJest) {
        if (czyJest == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Nie ma takiego zadania");
        }
    }

    // ===== READ: GET /api/zadania =====
    // status: wykonane | aktywne | przeterminowane | pilne
    @GetMapping
    public List<Map<String, Object>> lista(
            @RequestHeader(value = "Authorization", required = false) String naglowek,
            @RequestParam(required = false) String status) {

        String uzytkownik = jwt.pobierzId(naglowek);     // kto pyta (z tokena)

        // dodatkowy warunek zależny od wybranego statusu
        String filtr = "";
        if ("wykonane".equals(status))        filtr = " AND WYKONANE = 1";
        if ("aktywne".equals(status))         filtr = " AND WYKONANE = 0";
        if ("przeterminowane".equals(status)) filtr = " AND WYKONANE = 0 AND TERMIN < SYSDATE";
        if ("pilne".equals(status))           filtr = " AND WYKONANE = 0 AND PILNE = 1";

        // STATUS wylicza baza: zrobione / po terminie / aktywne
        String sql = "SELECT ID_ZADANIA AS ID, NAZWA, OPIS, "
                + "TO_CHAR(TERMIN, 'YYYY-MM-DD HH24:MI') AS TERMIN, PILNE, WYKONANE, "
                + "CASE WHEN WYKONANE = 1 THEN 'WYKONANE' "
                + "WHEN TERMIN < SYSDATE THEN 'PRZETERMINOWANE' "
                + "ELSE 'AKTYWNE' END AS STATUS "
                + "FROM ZADANIA WHERE \"ID_UŻYTKOWNIK\" = ?" + filtr
                + " ORDER BY WYKONANE, PILNE DESC, ZADANIA.TERMIN";

        return jdbc.queryForList(sql, uzytkownik);
    }

    // ===== CREATE: POST /api/zadania =====
    @PostMapping
    public Map<String, Object> dodaj(
            @RequestHeader(value = "Authorization", required = false) String naglowek,
            @RequestBody Zadanie z) {

        String uzytkownik = jwt.pobierzId(naglowek);
        sprawdz(z);

        long id = jdbc.queryForObject("SELECT SEQ_ZADANIA.NEXTVAL FROM DUAL", Long.class);   // nowy numer

        jdbc.update("INSERT INTO ZADANIA (ID_ZADANIA, \"ID_UŻYTKOWNIK\", NAZWA, OPIS, DATA_UTWORZENIA, "
                        + "TERMIN, PILNE, WYKONANE) "
                        + "VALUES (?, ?, ?, ?, SYSDATE, TO_DATE(?, 'YYYY-MM-DD HH24:MI'), ?, ?)",
                id, uzytkownik, z.nazwa, z.opis, z.termin, z.pilne ? 1 : 0, z.wykonane ? 1 : 0);

        return Map.of("id", id, "komunikat", "Dodano zadanie");
    }

    // ===== UPDATE: PUT /api/zadania/5 (podajesz wszystkie pola zadania) =====
    @PutMapping("/{id}")
    public Map<String, Object> zmien(
            @RequestHeader(value = "Authorization", required = false) String naglowek,
            @PathVariable long id,
            @RequestBody Zadanie z) {

        String uzytkownik = jwt.pobierzId(naglowek);
        sprawdz(z);

        int czyJest = jdbc.update("UPDATE ZADANIA SET NAZWA = ?, OPIS = ?, "
                        + "TERMIN = TO_DATE(?, 'YYYY-MM-DD HH24:MI'), PILNE = ?, WYKONANE = ? "
                        + "WHERE ID_ZADANIA = ? AND \"ID_UŻYTKOWNIK\" = ?",
                z.nazwa, z.opis, z.termin, z.pilne ? 1 : 0, z.wykonane ? 1 : 0, id, uzytkownik);

        sprawdzCzyZnaleziono(czyJest);
        return Map.of("komunikat", "Zmieniono zadanie");
    }

    // ===== "ZROBIONE": PATCH /api/zadania/5/zrobione   (cofnięcie: ?wartosc=false) =====
    @PatchMapping("/{id}/zrobione")
    public Map<String, Object> zrobione(
            @RequestHeader(value = "Authorization", required = false) String naglowek,
            @PathVariable long id,
            @RequestParam(defaultValue = "true") boolean wartosc) {

        String uzytkownik = jwt.pobierzId(naglowek);

        int czyJest = jdbc.update("UPDATE ZADANIA SET WYKONANE = ? WHERE ID_ZADANIA = ? AND \"ID_UŻYTKOWNIK\" = ?",
                wartosc ? 1 : 0, id, uzytkownik);

        sprawdzCzyZnaleziono(czyJest);
        return Map.of("komunikat", "Zmieniono status zadania");
    }

    // ===== DELETE: DELETE /api/zadania/5 =====
    @DeleteMapping("/{id}")
    public Map<String, Object> usun(
            @RequestHeader(value = "Authorization", required = false) String naglowek,
            @PathVariable long id) {

        String uzytkownik = jwt.pobierzId(naglowek);

        int czyJest = jdbc.update("DELETE FROM ZADANIA WHERE ID_ZADANIA = ? AND \"ID_UŻYTKOWNIK\" = ?",
                id, uzytkownik);

        sprawdzCzyZnaleziono(czyJest);
        return Map.of("komunikat", "Usunieto zadanie");
    }
}
