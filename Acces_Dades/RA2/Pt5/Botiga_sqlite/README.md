# Botiga Online (Java + JDBC + SQLite)

Aplicació de consola desenvolupada en Java amb JDBC per gestionar una botiga online sobre SQLite. Permet realitzar el CRUD de clients, productes i descomptes, crear comandes amb control d'estoc mitjançant transaccions (`commit`/`rollback`), aplicar descomptes amb `Savepoint` i consultar l'historial de comandes mitjançant consultes `JOIN`.

---

## Requisits previs

* **Java JDK** (17 o superior).
* **Driver JDBC de SQLite** (`lib/sqlite-jdbc.jar`, inclòs dins del repositori).
* **Terminal Bash** (natiu a Linux/macOS, o **Git Bash** a Windows) o un editor com **Visual Studio Code**.
* *(No requereix servidor extern de bases de dades ni Maven, ja que SQLite s'executa de manera embeguda sobre un fitxer local).*

---

## 1. Inicialització de la Base de Dades (SQLite)

La creació de la base de dades és **automàtica** en arrencar l'aplicació:

1. En iniciar-se `BotigaOnline.java`, el mètode `Connexio.crearTaules()` llegeix l'script `sql/schema.sql` i crea el fitxer `botiga.db` a l'arrel del projecte.
2. Es generen automàticament les taules (`Clients`, `Productes`, `Comandes`, `LiniesComanda`, `Descomptes`) i s'insereixen les dades inicials de prova (clients, productes, descomptes i dues comandes d'exemple per al client 1) utilitzant `IF NOT EXISTS` i `INSERT OR IGNORE` per evitar duplicats en execucions posteriors.
3. Cada connexió activa la comprovació d'integritat referencial mitjançant `PRAGMA foreign_keys = ON;`.

*(Nota: Si en algun moment vols reiniciar la base de dades des de zero, només has d'esborrar el fitxer `botiga.db` i tornar a executar el programa).*

---

## 2. Compilació i execució

Obre un terminal situat a l'arrel de la carpeta del projecte i executa l'script corresponent al teu sistema operatiu:

### En Linux / macOS
```bash
bash executar.sh
```
*(L'script compila els fitxers de `src/` dins de la carpeta `out/` i executa `BotigaOnline` amb el separador de classpath `:`).*

### En Windows (Git Bash)
Com que la màquina virtual de Java a Windows utilitza `;` al classpath i codificació de consola pròpia, fes servir l'script adaptat:
```bash
bash executar_w10.sh
```
*(Alternativament, pots obrir el projecte a **Visual Studio Code**, afegir `lib/sqlite-jdbc.jar` a **JAVA PROJECTS > Referenced Libraries** i executar directament el mètode `main` de `src/BotigaOnline.java`).*

---

## Estructura del projecte

```text
Botiga_sqlite/
├── lib/
│   └── sqlite-jdbc.jar          # Llibreria JDBC per a SQLite
├── out/                         # Fitxers .class compilats (generat automàticament)
├── sql/
│   └── schema.sql               # Script DDL i dades inicials de prova
├── src/
│   ├── util/
│   │   └── Connexio.java        # Gestió de la connexió JDBC i creació de taules
│   ├── model/
│   │   ├── Client.java          # POJO Client
│   │   ├── Producte.java        # POJO Producte
│   │   ├── Comanda.java         # POJO Comanda
│   │   ├── LiniaComanda.java    # POJO LiniaComanda
│   │   └── Descompte.java       # POJO Descompte
│   ├── dao/
│   │   ├── ClientDAO.java       # CRUD de clients
│   │   ├── ProducteDAO.java     # CRUD de productes
│   │   ├── DescompteDAO.java    # CRUD de descomptes
│   │   ├── ComandaDAO.java      # Transaccions, control d'estoc i Savepoints
│   │   └── ConsultesDAO.java    # Consultes amb JOIN per client
│   └── BotigaOnline.java        # Classe principal amb el menú interactiu
├── botiga.db                    # Fitxer de base de dades SQLite (generat en executar)
├── executar.sh                  # Script de compilació i execució (Linux/macOS)
├── executar_w10.sh              # Script de compilació i execució (Windows)
├── .gitignore                   # Exclusió de fitxers compilats i BD local
└── README.md                    # Documentació i instruccions d'ús
```

---

> **Nota:** La documentació d'aquest `README.md` s'ha redactat amb el suport d'intel·ligència artificial i ha estat revisada, adaptada i validada per l'autor del projecte.