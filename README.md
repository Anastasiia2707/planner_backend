# Planner – REST API

Backend planera zadań. Użytkownik rejestruje się, loguje i zarządza własnymi
zadaniami (termin, pilne, status: aktywne / wykonane / przeterminowane).

Projekt zespołowy. Moja część: backend i baza danych.

**Technologie:** Java 17, Spring Boot, Oracle, JWT, BCrypt, Docker, Maven

## Jak uruchomić
1. Baza: w folderze `baza` wpisz `docker compose up -d`, potem uruchom skrypt
   `baza/tabele.sql` w SQL Developerze (użytkownik `planner`, hasło `Planner_123`,
   host `localhost`, port `1521`, Service name `FREEPDB1`).
2. Backend: uruchom `PlannerWebApplication` w IntelliJ (adres: http://localhost:8080/api).

## Endpointy
- POST /api/rejestracja, POST /api/logowanie (zwracają token JWT)
- GET /api/ja (dane zalogowanego)
- GET, POST /api/zadania; PUT, DELETE /api/zadania/{id}; PATCH /api/zadania/{id}/zrobione

Endpointy zadań wymagają nagłówka `Authorization: Bearer <token>`.
Termin zadania: `RRRR-MM-DD GG:MM`, np. `2026-12-11 08:00`.