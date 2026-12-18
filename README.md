# Polish version (English version below)

# Planner – REST API

Backend planera zadań. Użytkownik rejestruje się, loguje i zarządza własnymi
zadaniami: każde zadanie ma termin, może być oznaczone jako pilne i ma status
(aktywne / wykonane / przeterminowane).

To **projekt zespołowy**. **Moja część: backend i baza danych.**

**Technologie:** Java 17, Spring Boot, Oracle Database, JWT, BCrypt, Docker, Maven

## Mój wkład

<!-- TODO: sprawdź tę listę i usuń to, czego nie robiłaś -->
- zaprojektowałam schemat bazy danych Oracle i napisałam skrypt SQL, który ją tworzy,
- uruchomiłam bazę danych w Dockerze,
- zaimplementowałam rejestrację i logowanie użytkowników,
- zabezpieczyłam hasła haszowaniem **BCrypt** (hasła nigdy nie są zapisywane jako zwykły tekst),
- zaimplementowałam uwierzytelnianie za pomocą tokenów **JWT**,
- zaimplementowałam endpointy REST do tworzenia, odczytu, edycji i usuwania zadań,
- zadbałam o to, żeby każdy użytkownik widział i zmieniał **tylko swoje zadania**.

## Jak to działa

1. Użytkownik się rejestruje (`POST /api/rejestracja`). Hasło jest haszowane
   algorytmem BCrypt, zanim trafi do bazy danych.
2. Użytkownik się loguje (`POST /api/logowanie`) i dostaje **token JWT**.
3. Każde zapytanie do endpointów zadań musi zawierać ten token w nagłówku:
   `Authorization: Bearer <token>`.
4. Backend odczytuje użytkownika z tokenu, więc każda operacja dotyczy tylko
   zadań zalogowanej osoby.

### Status zadania

| Status          | Znaczenie                                                  |
|-----------------|------------------------------------------------------------|
| aktywne         | zadanie nie jest wykonane, a termin jeszcze nie minął      |
| wykonane        | zadanie zostało oznaczone jako wykonane                    |
| przeterminowane | zadanie nie jest wykonane, a termin już minął              |

<!-- TODO: jeśli status przeterminowany jest liczony w konkretny sposób (np. w SQL albo w Javie), opisz to jednym zdaniem -->

## Baza danych

<!-- TODO: porównaj nazwy tabel i kolumn z baza/tabele.sql -->

| Tabela  | Zawartość                                                       |
|---------|-----------------------------------------------------------------|
| users   | konta użytkowników: dane logowania i hash hasła (BCrypt)        |
| tasks   | zadania: tytuł, termin, oznaczenie pilne, status, właściciel    |

Relacja: jeden użytkownik może mieć wiele zadań (1:N), a każde zadanie należy
do dokładnie jednego użytkownika.

## Jak uruchomić

### Wymagania
- Docker Desktop
- Java 17
- IntelliJ IDEA (albo Maven)
- Oracle SQL Developer

### Kroki
1. **Baza danych:** w folderze `baza` uruchom:
   ```bash
   docker compose up -d
   ```
   Potem uruchom skrypt `baza/tabele.sql` w SQL Developerze z takimi
   ustawieniami połączenia:
   - Host: `localhost`
   - Port: `1521`
   - Service name: `FREEPDB1`
   - Użytkownik: `planner` / Hasło: `Planner_123`
2. **Backend:** uruchom `PlannerWebApplication` w IntelliJ.
   API jest dostępne pod adresem: http://localhost:8080/api

## Endpointy

| Metoda | Endpoint                        | Opis                                      | Wymaga tokenu |
|--------|---------------------------------|-------------------------------------------|---------------|
| POST   | `/api/rejestracja`              | rejestracja nowego użytkownika, zwraca JWT | nie          |
| POST   | `/api/logowanie`                | logowanie, zwraca JWT                     | nie           |
| GET    | `/api/ja`                       | dane zalogowanego użytkownika             | tak           |
| GET    | `/api/zadania`                  | lista zadań użytkownika                   | tak           |
| POST   | `/api/zadania`                  | dodanie nowego zadania                    | tak           |
| PUT    | `/api/zadania/{id}`             | edycja zadania                            | tak           |
| DELETE | `/api/zadania/{id}`             | usunięcie zadania                         | tak           |
| PATCH  | `/api/zadania/{id}/zrobione`    | oznaczenie zadania jako wykonane          | tak           |

Format terminu zadania: `RRRR-MM-DD GG:MM`, np. `2026-12-11 08:00`.

## Przykładowe zapytania

<!-- TODO: zamień nazwy pól w JSON-ie na te, których naprawdę używa Twoje API -->

**Logowanie:**
```http
POST /api/logowanie
Content-Type: application/json

{
  "email": "anna@example.com",
  "password": "secret123"
}
```

Odpowiedź:
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9..."
}
```

**Dodanie zadania:**
```http
POST /api/zadania
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
Content-Type: application/json

{
  "title": "Przygotować prezentację",
  "deadline": "2026-12-11 08:00",
  "urgent": true
}
```

## Czego się nauczyłam

- jak budować REST API w Spring Boot,
- jak zaprojektować bazę danych dla aplikacji webowej i połączyć ją z Javą,
- jak działa uwierzytelnianie użytkowników za pomocą tokenów JWT,
- dlaczego hasła trzeba haszować i jak to zrobić za pomocą BCrypt,
- jak chronić dane, żeby każdy użytkownik miał dostęp tylko do swoich rekordów,
- jak uruchomić bazę danych w Dockerze,
- jak pracować w zespole nad wspólnym projektem.

# English version 

# Planner – REST API

Backend of a task planner. A user registers, logs in and manages their own
tasks: each task has a deadline, can be marked as urgent and has a status
(active / done / overdue).

This is a **team project**. **My part: the backend and the database.**

**Technologies:** Java 17, Spring Boot, Oracle Database, JWT, BCrypt, Docker, Maven

## My contribution

<!-- TODO: check this list and remove anything you did not do -->
- designed the Oracle database schema and wrote the SQL script that creates it,
- set up the database in Docker,
- implemented user registration and login,
- secured passwords with **BCrypt** hashing (passwords are never stored as plain text),
- implemented authentication with **JWT** tokens,
- implemented the REST endpoints for creating, reading, updating and deleting tasks,
- made sure each user can see and change **only their own tasks**.

## How it works

1. The user registers (`POST /api/rejestracja`). The password is hashed with
   BCrypt before it is saved in the database.
2. The user logs in (`POST /api/logowanie`) and receives a **JWT token**.
3. Every request to the task endpoints must include this token in the header:
   `Authorization: Bearer <token>`.
4. The backend reads the user from the token, so every operation applies only
   to the tasks of the logged-in user.

### Task status

| Status  | Meaning                                      |
|---------|----------------------------------------------|
| active  | the task is not done and the deadline has not passed |
| done    | the task was marked as done                  |
| overdue | the task is not done and the deadline has passed |

<!-- TODO: if overdue is calculated in a specific way (e.g. in SQL or in Java), describe it in one sentence -->

## Database

<!-- TODO: check table and column names against baza/tabele.sql -->

| Table   | Contents                                                    |
|---------|-------------------------------------------------------------|
| users   | user accounts: login data and the BCrypt password hash      |
| tasks   | tasks: title, deadline, urgent flag, status, owner (user)   |

Relationship: one user can have many tasks (1:N), each task belongs to exactly one user.

## How to run

### Requirements
- Docker Desktop
- Java 17
- IntelliJ IDEA (or Maven)
- Oracle SQL Developer

### Steps
1. **Database:** in the `baza` folder run:
   ```bash
   docker compose up -d
   ```
   Then run the `baza/tabele.sql` script in SQL Developer with these
   connection settings:
   - Host: `localhost`
   - Port: `1521`
   - Service name: `FREEPDB1`
   - User: `planner` / Password: `Planner_123`
2. **Backend:** run `PlannerWebApplication` in IntelliJ.
   The API is available at: http://localhost:8080/api

## Endpoints

| Method | Endpoint                        | Description                        | Token required |
|--------|---------------------------------|------------------------------------|----------------|
| POST   | `/api/rejestracja`              | register a new user, returns JWT   | no             |
| POST   | `/api/logowanie`                | log in, returns JWT                | no             |
| GET    | `/api/ja`                       | data of the logged-in user         | yes            |
| GET    | `/api/zadania`                  | list of the user's tasks           | yes            |
| POST   | `/api/zadania`                  | create a new task                  | yes            |
| PUT    | `/api/zadania/{id}`             | update a task                      | yes            |
| DELETE | `/api/zadania/{id}`             | delete a task                      | yes            |
| PATCH  | `/api/zadania/{id}/zrobione`    | mark a task as done                | yes            |

Task deadline format: `YYYY-MM-DD HH:MM`, e.g. `2026-12-11 08:00`.

## Example requests

<!-- TODO: replace the JSON field names with the ones your API really uses -->

**Log in:**
```http
POST /api/logowanie
Content-Type: application/json

{
  "email": "anna@example.com",
  "password": "secret123"
}
```

Response:
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9..."
}
```

**Create a task:**
```http
POST /api/zadania
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
Content-Type: application/json

{
  "title": "Prepare presentation",
  "deadline": "2026-12-11 08:00",
  "urgent": true
}
```

## What I learned

- how to build a REST API with Spring Boot,
- how to design a database for a web application and connect it to Java,
- how user authentication works with JWT tokens,
- why passwords must be hashed and how to do it with BCrypt,
- how to protect data so that each user has access only to their own records,
- how to run a database in Docker,
- how to work in a team on a shared project.
