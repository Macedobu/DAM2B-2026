-- Taula de clients
CREATE TABLE IF NOT EXISTS Clients (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nom VARCHAR(100) NOT NULL,
    correu VARCHAR(100) UNIQUE NOT NULL
);

-- Taula de productes
CREATE TABLE IF NOT EXISTS Productes (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nom VARCHAR(100) NOT NULL,
    preu DECIMAL(10,2) NOT NULL,
    estoc INT NOT NULL
);

-- Taula de comandes
CREATE TABLE IF NOT EXISTS Comandes (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    client_id INT NOT NULL,
    data TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    total DECIMAL(10,2) DEFAULT 0,
    FOREIGN KEY (client_id) REFERENCES Clients(id)
);

-- Taula de línies de comanda
CREATE TABLE IF NOT EXISTS LiniesComanda (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    comanda_id INT NOT NULL,
    producte_id INT NOT NULL,
    quantitat INT NOT NULL,
    preuUnitari DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (comanda_id) REFERENCES Comandes(id),
    FOREIGN KEY (producte_id) REFERENCES Productes(id)
);

-- Taula de descomptes (per producte)
CREATE TABLE IF NOT EXISTS Descomptes (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    producte_id INT NOT NULL,
    tipus TEXT NOT NULL CHECK (tipus IN ('%', '€')),
    valor DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (producte_id) REFERENCES Productes(id)
);

-- Inserció de dades de prova (amb ID fix i OR IGNORE perquè no falli si s'executa més d'un cop)
INSERT OR IGNORE INTO Clients (id, nom, correu) VALUES
(1, 'Anna', 'anna@example.com'),
(2, 'Pere', 'pere@example.com');

INSERT OR IGNORE INTO Productes (id, nom, preu, estoc) VALUES
(1, 'Ratolí', 19.99, 20),
(2, 'Teclat', 29.99, 15),
(3, 'Pantalla', 120.00, 10);

INSERT OR IGNORE INTO Descomptes (id, producte_id, tipus, valor) VALUES
(1, 1, '%', 10), -- 10% de descompte en Ratolí 
(2, 3, '€', 20); -- 20€ de descompte en Pantalla 

-- Comandes de prova per al client 1 (Anna)
-- Comanda 1: 2 Ratolins (19.99 * 2 = 39.98 - 10% = 35.98) + 1 Teclat (29.99, sense descompte) = 65.97 €
INSERT OR IGNORE INTO Comandes (id, client_id, total) VALUES
(1, 1, 65.97),
-- Comanda 2: 1 Pantalla (120.00 - 20€ = 100.00 €)
(2, 1, 100.00);

-- Línies de comanda associades
INSERT OR IGNORE INTO LiniesComanda (id, comanda_id, producte_id, quantitat, preuUnitari) VALUES
(1, 1, 1, 2, 19.99),
(2, 1, 2, 1, 29.99),
(3, 2, 3, 1, 120.00);