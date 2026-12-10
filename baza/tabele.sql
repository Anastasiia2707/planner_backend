-- Tabele dla aplikacji Planner (Oracle) --

CREATE TABLE "UŻYTKOWNIK" (
                              "ID_UŻYTKOWNIK" VARCHAR2(6)   NOT NULL,
                              "IMIE"          VARCHAR2(15)  NOT NULL,
                              "NAZWISKO"      VARCHAR2(15)  NOT NULL,
                              "EMAIL"         VARCHAR2(100) NOT NULL,
                              "HASLO_HASH"    VARCHAR2(255),
                              CONSTRAINT "PK_UZYTKOWNIK" PRIMARY KEY ("ID_UŻYTKOWNIK"),
                              CONSTRAINT "UQ_UZYTKOWNIK_EMAIL" UNIQUE ("EMAIL")
);

CREATE TABLE "ZADANIA" (
                           "ID_ZADANIA"      NUMBER(10,0)  NOT NULL,
                           "ID_UŻYTKOWNIK"   VARCHAR2(6)   NOT NULL,
                           "NAZWA"           VARCHAR2(100) NOT NULL,
                           "OPIS"            VARCHAR2(255),
                           "DATA_UTWORZENIA" DATE DEFAULT SYSDATE,
                           "TERMIN"          DATE NOT NULL,
                           "PILNE"           NUMBER(1) DEFAULT 0 NOT NULL,
                           "WYKONANE"        NUMBER(1) DEFAULT 0 NOT NULL,
                           CONSTRAINT "PK_ZADANIA" PRIMARY KEY ("ID_ZADANIA"),
                           CONSTRAINT "FK_ZADANIA_UZYTKOWNIK" FOREIGN KEY ("ID_UŻYTKOWNIK")
                               REFERENCES "UŻYTKOWNIK" ("ID_UŻYTKOWNIK"),
                           CONSTRAINT "CK_ZADANIA_PILNE" CHECK ("PILNE" IN (0, 1)),
                           CONSTRAINT "CK_ZADANIA_WYKONANE" CHECK ("WYKONANE" IN (0, 1))
);

CREATE SEQUENCE SEQ_UZYTKOWNIK START WITH 10 INCREMENT BY 1 NOCACHE;
CREATE SEQUENCE SEQ_ZADANIA    START WITH 10 INCREMENT BY 1 NOCACHE;

-- Dane testowe. Hasło obu użytkowników: Haslo1234 (zapisane jako hash BCrypt).
INSERT INTO "UŻYTKOWNIK" ("ID_UŻYTKOWNIK","IMIE","NAZWISKO","EMAIL","HASLO_HASH")
VALUES ('1','Anna','Kowalska','anna.kow@gmail.com','$2a$12$qdoUGkRaHAheivAI/4g/NOVT8/vWeB5VT4qUqSfP28Snpg4NpJrJW');
INSERT INTO "UŻYTKOWNIK" ("ID_UŻYTKOWNIK","IMIE","NAZWISKO","EMAIL","HASLO_HASH")
VALUES ('2','Jan','Kowalski','kowalskijan@gmail.com','$2a$12$qdoUGkRaHAheivAI/4g/NOVT8/vWeB5VT4qUqSfP28Snpg4NpJrJW');

INSERT INTO "ZADANIA" ("ID_ZADANIA","ID_UŻYTKOWNIK","NAZWA","OPIS","TERMIN","PILNE","WYKONANE")
VALUES (1,'1','Zrobic prezentacje','15 stron', TO_DATE('2026-12-15 12:00','YYYY-MM-DD HH24:MI'), 1, 0);
INSERT INTO "ZADANIA" ("ID_ZADANIA","ID_UŻYTKOWNIK","NAZWA","OPIS","TERMIN","PILNE","WYKONANE")
VALUES (2,'1','Oddac ksiazki','biblioteka', TO_DATE('2026-12-01 10:00','YYYY-MM-DD HH24:MI'), 0, 0);
INSERT INTO "ZADANIA" ("ID_ZADANIA","ID_UŻYTKOWNIK","NAZWA","OPIS","TERMIN","PILNE","WYKONANE")
VALUES (3,'1','Kupic mleko','2 litry', TO_DATE('2026-12-09 18:00','YYYY-MM-DD HH24:MI'), 0, 1);
INSERT INTO "ZADANIA" ("ID_ZADANIA","ID_UŻYTKOWNIK","NAZWA","OPIS","TERMIN","PILNE","WYKONANE")
VALUES (4,'2','Zrobic projekt','przedmiot: BD', TO_DATE('2027-01-28 12:00','YYYY-MM-DD HH24:MI'), 0, 0);

COMMIT;