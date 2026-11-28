<div align="center">

# 🎪 EventManager

### Application Desktop de Gestion d'Événements et de Billetterie

[![Java](https://img.shields.io/badge/Java-27-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://www.oracle.com/java/)
[![Swing](https://img.shields.io/badge/Java_Swing-GUI-007396?style=for-the-badge&logo=java&logoColor=white)](https://docs.oracle.com/javase/tutorial/uiswing/)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?style=for-the-badge&logo=mysql&logoColor=white)](https://www.mysql.com/)
[![Maven](https://img.shields.io/badge/Maven-3.9-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)](https://maven.apache.org/)
[![JDBC](https://img.shields.io/badge/JDBC-Connector_9.1-005C84?style=for-the-badge&logo=database&logoColor=white)]()
[![ZXing](https://img.shields.io/badge/ZXing-QR_Code-000000?style=for-the-badge&logo=qrcode&logoColor=white)](https://github.com/zxing/zxing)

---

**Projet réalisé par**  
**Khalil LAKNIFLI** & **Ibrahim OURHANIM**  
Année académique 2026 – 2027

</div>

---

## 📋 À propos

**EventManager** est une application desktop complète développée en **Java Swing** avec **JDBC** et **MySQL**, permettant de gérer l'intégralité du cycle de vie des événements et de la billetterie :

- 🎫 Création, gestion et planification des événements
- 🔐 Authentification sécurisée avec hachage **SHA-256**
- 🏛️ Gestion des salles / lieux et des catégories
- 🛒 Réservation de billets avec calcul automatique du montant
- 💳 Simulation de paiement sécurisé (CB / PayPal)
- 📱 Génération de billets électroniques nominatifs avec **QR Code**
- ✅ Contrôle d'accès à l'entrée (scan / saisie de code)
- 🤖 Recommandation intelligente basée sur les préférences du client
- 📊 Tableau de bord administrateur avec KPI et graphiques statistiques
- 🖨️ Impression / Export PDF des billets
- 📥 Export CSV des réservations (compatible Excel)

---

## 🛠️ Stack Technique

| Technologie | Rôle |
|:---:|:---|
| **Java 27** | Langage principal |
| **Java Swing** | Interface graphique moderne et responsive |
| **JDBC** | Connexion à la base de données |
| **MySQL** | Base de données relationnelle |
| **Maven** | Build & gestion des dépendances |
| **ZXing 3.5.3** | Génération de QR Codes |
| **SHA-256** | Hachage sécurisé des mots de passe |

---

## 📁 Architecture du Projet

```
EventManager/
├── 📄 pom.xml                           # Configuration Maven & dépendances
├── 📄 README.md
├── 📄 run.bat                           # Lancement en 1 clic (Windows)
├── 📂 database/
│   └── event_manager.sql               # Script SQL (tables + données de test)
└── 📂 src/main/java/com/eventmanager/
    ├── Main.java                        # Point d'entrée
    ├── 📂 database/
    │   └── DatabaseConnection.java      # Pool de connexion JDBC
    ├── 📂 model/                        # Entités métier
    │   ├── User.java
    │   ├── Event.java
    │   ├── Client.java
    │   ├── Categorie.java
    │   ├── Salle.java
    │   ├── Ticket.java
    │   ├── Reservation.java
    │   └── IssuedTicket.java            # Billet nominatif avec QR & statut
    ├── 📂 dao/                          # Couche d'accès aux données
    │   ├── UserDAO.java                 # Login, inscription, SHA-256
    │   ├── EventDAO.java
    │   ├── ClientDAO.java
    │   ├── CategorieDAO.java
    │   ├── SalleDAO.java
    │   ├── TicketDAO.java
    │   ├── ReservationDAO.java          # Réservations & paiements
    │   └── IssuedTicketDAO.java         # Contrôle d'accès & validation
    ├── 📂 ui/                           # Interface utilisateur Swing
    │   ├── LoginFrame.java              # Connexion & inscription client
    │   ├── MainFrame.java               # Layout : TopBar + Sidebar + Pages
    │   ├── DashboardPanel.java          # KPIs, événements à venir
    │   ├── EventsPanel.java             # Cartes événements & filtres
    │   ├── CalendarPanel.java           # Planning mensuel
    │   ├── ReservationsPanel.java       # Suivi & QR Codes
    │   ├── TicketsPanel.java            # Gestion des types de billets
    │   ├── ClientsPanel.java            # CRUD clients
    │   ├── SallesPanel.java             # CRUD salles
    │   ├── ReportsPanel.java            # Statistiques & graphiques
    │   ├── SettingsPanel.java           # Paramètres & catégories
    │   ├── PaymentSimulationDialog.java # Simulation paiement CB/PayPal
    │   ├── TicketViewerDialog.java      # Affichage billets + QR Code
    │   └── TicketCheckInDialog.java     # Scanner / contrôle d'entrée
    ├── 📂 exception/                    # Exceptions métier
    │   ├── BusinessException.java
    │   ├── CapacityExceededException.java
    │   └── ResourceNotFoundException.java
    └── 📂 utils/                        # Utilitaires
        ├── UIUtils.java                 # Design system (couleurs, fonts, composants)
        ├── PasswordUtils.java           # Hachage SHA-256
        ├── QRCodeUtils.java             # Génération QR Code (ZXing)
        ├── ValidationUtils.java         # Validation des champs
        ├── TicketPrintUtils.java        # Impression / PDF des billets
        └── ExportUtils.java             # Export CSV (UTF-8 BOM)
```

---

## ⚡ Démarrage Rapide

### Prérequis

- **JDK 21+** installé
- **MySQL** démarré (via XAMPP ou service Windows)
- **Maven 3.9+** installé

### 1. Cloner le dépôt

```bash
git clone https://github.com/KvalixX/Application-desktop-de-gestion-d-v-nements-et-de-billetterie.git
cd Application-desktop-de-gestion-d-v-nements-et-de-billetterie
```

### 2. Importer la base de données

```bash
mysql -u root < database/event_manager.sql
```
> Ou importer `database/event_manager.sql` via **phpMyAdmin**.

### 3. Lancer l'application

**Option A** — Double-clic sur `run.bat`

**Option B** — Via Maven :
```bash
mvn compile exec:java
```

**Option C** — Dans l'IDE : exécuter `Main.java` avec le débogueur Java.

---

## 🔑 Comptes de Test

| Rôle | Email | Mot de passe |
|:---:|:---|:---|
| 🛡️ **Admin** | `admin@eventmanager.com` | `admin123` |
| 👤 **Client** | `client@eventmanager.com` | `client123` |

> Vous pouvez aussi créer un compte client depuis l'écran de connexion.

---

## ⚙️ Configuration de la Base de Données

Les paramètres de connexion se trouvent dans `DatabaseConnection.java` :

| Paramètre | Valeur |
|:---|:---|
| Hôte | `localhost` |
| Port | `3306` |
| Base | `event_manager` |
| Utilisateur | `root` |
| Mot de passe | *(vide — XAMPP par défaut)* |

---

## ✅ Couverture du Cahier des Charges

| Section | Fonctionnalité | Statut |
|:---:|:---|:---:|
| 4.1 | Authentification & Inscription (SHA-256) | ✅ |
| 4.2 – 4.6 | Événements, Catégories, Lieux & Billets (CRUD) | ✅ |
| 4.7 | Réservation avec vérification des disponibilités | ✅ |
| 4.8 | Simulation de Paiement (CB / PayPal) | ✅ |
| 4.9 | Billetterie & QR Code (ZXing) | ✅ |
| 4.10 | Contrôle d'accès à l'entrée | ✅ |
| 4.11 | Dashboard avec KPI & graphiques | ✅ |
| 4.12 | Export CSV & Impression PDF | ✅ |
| 4.13 | Recommandation Intelligente | ✅ |

---

## 🛡️ Gestion des Exceptions

- `CapacityExceededException` — Nombre de places dépasse la capacité de la salle
- `ResourceNotFoundException` — Événement, client ou billet introuvable
- `BusinessException` — Erreur métier générique (réservation invalide, etc.)

---

## 📄 Licence

Ce projet est un **travail académique** réalisé dans le cadre du module de Programmation Java — Année 2026-2027.

---

<div align="center">

**Développé avec ❤️ par Khalil LAKNIFLI & Ibrahim OURHANIM**

</div>
