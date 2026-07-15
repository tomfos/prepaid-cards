# Plateforme de Centralisation KYC et de Vente de Cartes Prépayées — Afriland First Bank

Plateforme complète (backend + frontend) de centralisation KYC et de vente de cartes bancaires
prépayées, développée à partir du cahier des charges [`imp-doc/cdc v2.docx`](imp-doc/cdc%20v2.docx)
et du schéma de base de données [`imp-doc/schema_bd_cartes_prepayees.sql`](imp-doc/schema_bd_cartes_prepayees.sql).

## Structure du dépôt

```
angular-front/
├── backend/     Backend Spring Boot (Java 21) — API REST, 13 modules métier
├── frontend/    Frontend Angular (v22, standalone, signals, zoneless)
├── imp-doc/     Cahier des charges, schéma BD, diagrammes de classes
├── docker-compose.yml   Orchestration (backend, PostgreSQL, Adminer, MinIO)
└── GUIDE_TEST_ENDPOINTS_BACKEND.docx   Guide pas-à-pas pour tester les 56 endpoints
```

## Backend — démarrage rapide

Le backend est entièrement conteneurisé : aucune installation locale de Java, Maven ou
PostgreSQL n'est nécessaire, seul **Docker Desktop** est requis.

```bash
docker compose up --build -d      # démarre backend + postgres + adminer + minio
docker compose ps                 # vérifie que tout est "healthy" / "Up"
curl http://localhost:8081/actuator/health   # {"status":"UP"}
```

Swagger UI (test interactif de l'API) : **http://localhost:8081/swagger-ui.html**

Pour une procédure détaillée, sans aucune étape sous-entendue (lancement depuis IntelliJ,
authentification, test de chacun des 56 endpoints, utilisation d'Adminer et de la console
MinIO), voir **[`GUIDE_TEST_ENDPOINTS_BACKEND.docx`](GUIDE_TEST_ENDPOINTS_BACKEND.docx)**.

### Services et ports

| Service | URL | Rôle |
|---|---|---|
| Backend (API + Swagger UI) | http://localhost:8081 | API REST, port non-défaut |
| PostgreSQL | localhost:5432 | Base de données applicative |
| Adminer | http://localhost:8082 | Consultation de la base de données |
| MinIO API (S3) | http://localhost:9000 | Stockage des documents KYC (collecte) |
| MinIO Console | http://localhost:9001 | Interface web du stockage MinIO |

### Comptes de démonstration

Créés automatiquement au premier démarrage (base vide). Mot de passe identique pour tous : `Password123!`

| Identifiant | Rôle |
|---|---|
| `a.tchoupo` (POST /auth/login/employe) | admin |
| `m.ngo` | gestionnaire |
| `p.eyenga` | agent |
| `s.fouda` | comptable |
| `j.ateba` | lecture_seule |
| `admin@kolafintech.cm` (POST /auth/login/partenaire) | partenaire_admin (actif) |
| `admin@microcred.cm` | partenaire_admin (partenaire **suspendu**, connexion refusée) |

### Architecture technique

- **Monolithe modulaire** (Java 21, Spring Boot 3.3.5) : un seul service, packages séparés par domaine métier.
- **PostgreSQL 16** avec **Flyway** comme unique source de vérité du schéma (`ddl-auto: validate`).
- **Authentification JWT** stateless, permissions par rôle (`@PreAuthorize`), cloisonnement multi-tenant strict côté serveur (un partenaire ne peut jamais voir les données d'un autre).
- **MinIO** (S3) pour le stockage temporaire des documents KYC à la collecte, puis **rapatriement planifié** vers un stockage NAS (archivage long terme) avec vérification d'intégrité (empreinte SHA-256).
- **Swagger / OpenAPI** (springdoc) pour la documentation et le test interactif de l'API.
- **Server-Sent Events** pour les flux temps réel (transactions, tableau de bord).
- Tableau de bord alimenté par de vraies métriques Micrometer/Actuator (pas de données simulées).

13 modules métier : Authentification, Partenaires, Utilisateurs (internes + partenaire),
Credentials API / Tokens, Dossiers KYC, Transactions, Commandes & Cartes, Notifications,
Journal d'audit, Tableau de bord, Temps réel, Rapatriement NAS.

### Limites connues (assumées et documentées)

- Le module **Paiement** du cahier des charges d'origine a été volontairement abandonné (décision
  produit) : seul le module **Transactions** existe, adossé à la table `transaction_flux`.
- Aucun **export Excel** n'est implémenté côté backend, malgré la permission `export.executer`
  héritée du modèle de permissions du frontend.
- Le stockage **NAS** est un répertoire disque local conteneurisé, traité comme l'équivalent
  pratique d'un partage réseau monté (SMB/NFS) — aucune image Docker de "NAS réel" comparable à
  MinIO pour S3 n'existe.

## Frontend — démarrage rapide

```bash
cd frontend
npm install
npm start        # ng serve — http://localhost:4200
```

Voir [`frontend/README.md`](frontend/README.md) pour le détail (comptes de démonstration
frontend, données simulées, etc. — certaines informations de ce fichier concernant l'absence de
backend sont désormais obsolètes, le backend étant maintenant disponible dans `backend/`).
