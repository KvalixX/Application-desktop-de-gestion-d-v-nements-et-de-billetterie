-- ============================================================================
-- Base de données : event_manager
-- Projet : Application desktop de gestion d'événements et de billetterie
-- Binôme : Khalil LAKNIFLI & Ibrahim OURHANIM (2026-2027)
-- ============================================================================

DROP DATABASE IF EXISTS event_manager;
CREATE DATABASE event_manager CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE event_manager;

-- ----------------------------------------------------------------------------
-- 1. Table users (Administrateurs et Clients)
-- ----------------------------------------------------------------------------
CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role ENUM('ADMIN', 'CLIENT') NOT NULL DEFAULT 'CLIENT'
);

-- ----------------------------------------------------------------------------
-- 2. Table categories
-- ----------------------------------------------------------------------------
CREATE TABLE categories (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description TEXT
);

-- ----------------------------------------------------------------------------
-- 3. Table salles (Lieux / Venues)
-- ----------------------------------------------------------------------------
CREATE TABLE salles (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    location VARCHAR(200) NOT NULL,
    capacity INT NOT NULL CHECK (capacity > 0)
);

-- ----------------------------------------------------------------------------
-- 4. Table events
-- ----------------------------------------------------------------------------
CREATE TABLE events (
    id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    date DATE NOT NULL,
    time VARCHAR(20) NOT NULL,
    price DECIMAL(10, 2) NOT NULL CHECK (price >= 0),
    available_seats INT NOT NULL CHECK (available_seats >= 0),
    image VARCHAR(255) DEFAULT 'default_event.png',
    category_id INT NOT NULL,
    salle_id INT NOT NULL,
    status ENUM('Disponible', 'Complet', 'Annulé', 'Terminé') NOT NULL DEFAULT 'Disponible',
    CONSTRAINT fk_event_category FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE RESTRICT,
    CONSTRAINT fk_event_salle FOREIGN KEY (salle_id) REFERENCES salles(id) ON DELETE RESTRICT
);

-- ----------------------------------------------------------------------------
-- 5. Table clients
-- ----------------------------------------------------------------------------
CREATE TABLE clients (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    phone VARCHAR(30) NOT NULL
);

-- ----------------------------------------------------------------------------
-- 6. Table tickets (Types de billets configurés pour chaque événement)
-- ----------------------------------------------------------------------------
CREATE TABLE tickets (
    id INT AUTO_INCREMENT PRIMARY KEY,
    event_id INT NOT NULL,
    ticket_type ENUM('Standard', 'VIP', 'Premium') NOT NULL DEFAULT 'Standard',
    price DECIMAL(10, 2) NOT NULL CHECK (price >= 0),
    quantity INT NOT NULL CHECK (quantity >= 0),
    CONSTRAINT fk_ticket_event FOREIGN KEY (event_id) REFERENCES events(id) ON DELETE CASCADE
);

-- ----------------------------------------------------------------------------
-- 7. Table reservations
-- ----------------------------------------------------------------------------
CREATE TABLE reservations (
    id INT AUTO_INCREMENT PRIMARY KEY,
    client_id INT NOT NULL,
    event_id INT NOT NULL,
    ticket_id INT NOT NULL,
    quantity INT NOT NULL CHECK (quantity > 0),
    total_price DECIMAL(10, 2) NOT NULL CHECK (total_price >= 0),
    reservation_date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status ENUM('Confirmée', 'En attente', 'Annulée') NOT NULL DEFAULT 'Confirmée',
    CONSTRAINT fk_res_client FOREIGN KEY (client_id) REFERENCES clients(id) ON DELETE CASCADE,
    CONSTRAINT fk_res_event FOREIGN KEY (event_id) REFERENCES events(id) ON DELETE CASCADE,
    CONSTRAINT fk_res_ticket FOREIGN KEY (ticket_id) REFERENCES tickets(id) ON DELETE CASCADE
);

-- ----------------------------------------------------------------------------
-- 8. Table payments (Section 4.8 Cahier des charges : Simulation de paiement)
-- ----------------------------------------------------------------------------
CREATE TABLE payments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    reservation_id INT NOT NULL,
    payment_method ENUM('CARTE_BANCAIRE', 'PAYPAL') NOT NULL DEFAULT 'CARTE_BANCAIRE',
    amount DECIMAL(10, 2) NOT NULL,
    payment_date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status ENUM('PENDING', 'PAID', 'FAILED', 'REFUNDED') NOT NULL DEFAULT 'PAID',
    transaction_ref VARCHAR(100) NOT NULL,
    CONSTRAINT fk_pay_res FOREIGN KEY (reservation_id) REFERENCES reservations(id) ON DELETE CASCADE
);

-- ----------------------------------------------------------------------------
-- 9. Table issued_tickets (Section 4.9 & 4.10 : Billets nominatifs avec QR Code et statut d'entrée)
-- ----------------------------------------------------------------------------
CREATE TABLE issued_tickets (
    id INT AUTO_INCREMENT PRIMARY KEY,
    reservation_id INT NOT NULL,
    ticket_code VARCHAR(64) NOT NULL UNIQUE,
    holder_name VARCHAR(120) NOT NULL,
    status ENUM('VALID', 'USED', 'CANCELLED') NOT NULL DEFAULT 'VALID',
    used_at DATETIME NULL,
    CONSTRAINT fk_issued_res FOREIGN KEY (reservation_id) REFERENCES reservations(id) ON DELETE CASCADE
);

-- ============================================================================
-- DONNÉES DE DÉMONSTRATION
-- ============================================================================

-- Utilisateurs de test (mots de passe supportent texte brut ou SHA-256)
INSERT INTO users (name, email, password, role) VALUES
('Admin Principal', 'admin@eventmanager.com', 'admin123', 'ADMIN'),
('Client Démo', 'client@eventmanager.com', 'client123', 'CLIENT'),
('Salma Benali', 'salma.benali@email.com', 'client123', 'CLIENT');

-- Catégories (6)
INSERT INTO categories (name, description) VALUES
('Concert', 'Concerts live, musique acoustique et tournées nationales'),
('Sport', 'Compétitions sportives, tournois et galas'),
('Conférence', 'Conférences tech, business et séminaires professionnels'),
('Festival', 'Grands festivals culturels et musicaux'),
('Théâtre', 'Pièces de théâtre classiques et contemporaines'),
('Exposition', 'Expositions artistiques, design et photographie');

-- Salles (5)
INSERT INTO salles (name, location, capacity) VALUES
('Palais des Congrès', 'Boulevard Mohammed VI, Marrakech', 1200),
('Théâtre Royal', 'Avenue Hassan II, Marrakech', 800),
('Marrakech Arena', 'Route de Casablanca, Marrakech', 3500),
('Salle Atlas', 'Centre-ville Gueliz, Marrakech', 450),
('Grand Auditorium', 'Quartier Agdal, Rabat', 950);

-- Événements (12)
INSERT INTO events (title, description, date, time, price, available_seats, image, category_id, salle_id, status) VALUES
('Marrakech Music Festival', 'Une soirée exceptionnelle réunissant des artistes internationaux et locaux sur la grande scène.', '2026-11-28', '10:00', 250.00, 120, 'concert.png', 4, 3, 'Disponible'),
('Tech Summit Morocco', 'Conférence annuelle sur l''intelligence artificielle, le cloud et les startups au Maroc.', '2026-11-28', '11:00', 180.00, 85, 'conference.png', 3, 1, 'Disponible'),
('Gala de Tennis Atlas', 'Matchs d''exhibition avec des joueurs classés ATP dans une ambiance conviviale.', '2026-11-28', '14:00', 320.00, 60, 'sport.png', 2, 4, 'Disponible'),
('Nuit du Jazz & Soul', 'Concert acoustique intimiste avec quatuor de jazz contemporain.', '2026-11-28', '16:00', 200.00, 95, 'concert.png', 1, 2, 'Disponible'),
('Le Malade Imaginaire', 'Adaptation moderne de la célèbre pièce de Molière par la troupe nationale.', '2026-11-29', '18:00', 150.00, 110, 'theatre.png', 5, 2, 'Disponible'),
('Expo Art Contemporain', 'Découverte des jeunes talents de la peinture et sculpture marocaine.', '2026-11-29', '10:00', 90.00, 200, 'expo.png', 6, 4, 'Disponible'),
('Forum Cybersécurité 2026', 'Ateliers pratiques et tables rondes sur la sécurité des systèmes d''information.', '2026-11-30', '09:00', 300.00, 75, 'conference.png', 3, 1, 'Disponible'),
('Tournoi E-Sport Champions', 'Grande finale nationale avec les meilleures équipes du royaume.', '2026-12-01', '15:00', 120.00, 300, 'sport.png', 2, 3, 'Disponible'),
('Symphonie d''Hiver', 'L''orchestre philharmonique interprète les plus grands classiques.', '2026-12-05', '20:00', 280.00, 140, 'concert.png', 1, 2, 'Disponible'),
('Festival des Arts Populaires', 'Trois jours de spectacles, danses traditionnelles et gastronomie.', '2026-12-10', '17:00', 220.00, 500, 'festival.png', 4, 3, 'Disponible'),
('Design & Architecture Expo', 'Salon dédié aux architectes, designers et créateurs d''espace.', '2026-12-15', '11:00', 110.00, 160, 'expo.png', 6, 5, 'Disponible'),
('Soirée Humour & Stand-Up', 'Plateau de 5 humoristes pour une soirée 100% rire.', '2026-12-20', '21:00', 190.00, 0, 'theatre.png', 5, 4, 'Complet');

-- Clients (10)
INSERT INTO clients (name, email, phone) VALUES
('Client Démo', 'client@eventmanager.com', '0661-102030'),
('Salma Benali', 'salma.benali@email.com', '0662-458912'),
('Youssef El Amrani', 'youssef.amrani@email.com', '0663-774125'),
('Kenza Tazi', 'kenza.tazi@email.com', '0664-332198'),
('Omar Berrada', 'omar.berrada@email.com', '0665-998877'),
('Nadia Chraibi', 'nadia.chraibi@email.com', '0666-112233'),
('Amine Fassi', 'amine.fassi@email.com', '0667-445566'),
('Hajar Idrissi', 'hajar.idrissi@email.com', '0668-778899'),
('Mehdi Alaoui', 'mehdi.alaoui@email.com', '0669-223344'),
('Sofia Mansouri', 'sofia.mansouri@email.com', '0670-556677');

-- Tickets (plusieurs types par événement)
INSERT INTO tickets (event_id, ticket_type, price, quantity) VALUES
(1, 'Standard', 250.00, 80),
(1, 'VIP', 450.00, 30),
(1, 'Premium', 700.00, 10),
(2, 'Standard', 180.00, 60),
(2, 'VIP', 350.00, 25),
(3, 'Standard', 320.00, 40),
(3, 'VIP', 550.00, 20),
(4, 'Standard', 200.00, 70),
(4, 'Premium', 380.00, 25),
(5, 'Standard', 150.00, 90),
(5, 'VIP', 260.00, 20),
(6, 'Standard', 90.00, 200),
(7, 'Standard', 300.00, 50),
(7, 'VIP', 500.00, 25),
(8, 'Standard', 120.00, 250),
(8, 'VIP', 220.00, 50),
(9, 'Standard', 280.00, 100),
(9, 'Premium', 480.00, 40),
(10, 'Standard', 220.00, 400),
(10, 'VIP', 400.00, 100),
(11, 'Standard', 110.00, 160),
(12, 'Standard', 190.00, 0);

-- Réservations (10)
INSERT INTO reservations (client_id, event_id, ticket_id, quantity, total_price, reservation_date, status) VALUES
(1, 1, 1, 2, 500.00, '2026-11-20 10:15:00', 'Confirmée'),
(2, 1, 2, 1, 450.00, '2026-11-21 14:30:00', 'Confirmée'),
(3, 2, 4, 3, 540.00, '2026-11-22 09:45:00', 'Confirmée'),
(4, 3, 6, 2, 640.00, '2026-11-23 16:20:00', 'En attente'),
(5, 4, 8, 2, 400.00, '2026-11-24 11:00:00', 'Confirmée'),
(6, 5, 10, 4, 600.00, '2026-11-25 17:10:00', 'Confirmée'),
(7, 7, 13, 1, 300.00, '2026-11-26 13:05:00', 'Confirmée'),
(8, 8, 15, 3, 360.00, '2026-11-27 15:40:00', 'En attente'),
(1, 9, 17, 2, 560.00, '2026-11-27 18:20:00', 'Confirmée'),
(9, 10, 19, 2, 440.00, '2026-11-28 09:10:00', 'Annulée');

-- Paiements simulés
INSERT INTO payments (reservation_id, payment_method, amount, payment_date, status, transaction_ref) VALUES
(1, 'CARTE_BANCAIRE', 500.00, '2026-11-20 10:15:30', 'PAID', 'TXN-20261120-1015'),
(2, 'PAYPAL', 450.00, '2026-11-21 14:30:22', 'PAID', 'TXN-20261121-1430'),
(3, 'CARTE_BANCAIRE', 540.00, '2026-11-22 09:45:45', 'PAID', 'TXN-20261122-0945'),
(5, 'CARTE_BANCAIRE', 400.00, '2026-11-24 11:01:05', 'PAID', 'TXN-20261124-1101'),
(6, 'PAYPAL', 600.00, '2026-11-25 17:11:10', 'PAID', 'TXN-20261125-1711'),
(7, 'CARTE_BANCAIRE', 300.00, '2026-11-26 13:06:00', 'PAID', 'TXN-20261126-1306'),
(9, 'CARTE_BANCAIRE', 560.00, '2026-11-27 18:21:00', 'PAID', 'TXN-20261127-1821');

-- Billets émis avec codes uniques (pour scan / QR code)
INSERT INTO issued_tickets (reservation_id, ticket_code, holder_name, status, used_at) VALUES
(1, 'TCK-2026-0001-A', 'Client Démo (Billet 1)', 'VALID', NULL),
(1, 'TCK-2026-0001-B', 'Client Démo (Billet 2)', 'USED', '2026-11-28 10:05:00'),
(2, 'TCK-2026-0002-A', 'Salma Benali', 'VALID', NULL),
(3, 'TCK-2026-0003-A', 'Youssef El Amrani (Billet 1)', 'VALID', NULL),
(3, 'TCK-2026-0003-B', 'Youssef El Amrani (Billet 2)', 'VALID', NULL),
(3, 'TCK-2026-0003-C', 'Youssef El Amrani (Billet 3)', 'VALID', NULL),
(5, 'TCK-2026-0005-A', 'Omar Berrada', 'VALID', NULL),
(6, 'TCK-2026-0006-A', 'Nadia Chraibi (Billet 1)', 'VALID', NULL),
(9, 'TCK-2026-0009-A', 'Client Démo (Symphonie)', 'VALID', NULL);
