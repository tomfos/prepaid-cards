# Plateforme de Centralisation KYC et de Vente de Cartes Prépayées — Afriland First Bank

Frontend Angular (v22, standalone, signals, zoneless) du projet décrit dans le cahier des charges
`imp-doc/cdc v2.docx`. Ce dépôt couvre **uniquement le frontend** : le backend (Java Spring Boot,
conteneurisé) sera développé dans une phase ultérieure, après validation de ce prototype par le
chef de projet.

## Démarrer le projet

```bash
npm install
npm start        # ng serve — http://localhost:4200
npm run build    # build de production dans dist/frontend
```

Aucune configuration de backend n'est requise : toutes les données sont simulées en mémoire (voir
plus bas). L'application est immédiatement utilisable après `npm install && npm start`.

## Comptes de démonstration

Aucun mot de passe n'est vérifié (prototype). Sur l'écran de connexion, des raccourcis pré-remplissent
ces identifiants :

| Espace | Identifiant | Rôle |
|---|---|---|
| Banque | `cecile.mvondo` | Administrateur |
| Banque | `solange.belinga` | Gestionnaire |
| Banque | `junior.kamga` | Agent activateur |
| Banque | `romeo.biya` | Lecture seule (audit/conformité) |
| Partenaire | `partenariats@camccul.cm` | Administrateur partenaire (CamCCUL, EMF) |
| Partenaire | `tech@paynova.africa` | Administrateur partenaire (PayNova, FinTech) |

Le parcours client (souscription, paiement, suivi) est public : `/kyc/souscription`, `/kyc/suivi`.

## Architecture

```
src/app/
├── core/                    Couche transverse, sans UI
│   ├── models/               Interfaces TS miroir du diagramme de classes métier
│   ├── services/              Logique métier + store réactif (voir "Couche mock" ci-dessous)
│   ├── guards/                 authGuard (session), permissionGuard (rôle/permission par route)
│   └── utils/                  PAN masking, dates, export Excel, tons de badges, RNG seedé
├── shared/components/        Design system : shell, tableaux, graphiques, modales, icônes...
└── features/
    ├── auth/                  Connexion (employé AD / partenaire), accès refusé
    ├── public-kyc/            Souscription, paiement, suivi de dossier (aucune authentification)
    ├── bank/                  Espace Banque (11 écrans, guardé par profil "utilisateur_interne")
    └── partner/                Espace Partenaire (guardé par profil "partenaire_admin/operateur")
```

### Design system Afriland

Tokens dans `src/styles/_tokens.scss` : rouge Afriland (`#c8102e`) comme couleur de marque et comme
première teinte catégorielle des graphiques (validée CVD-safe, voir le rapport ci-dessous), gris et
noir pour le texte/les surfaces, thème clair exclusivement (§10.2 du cahier des charges).

```
node <dataviz-skill>/scripts/validate_palette.js \
  "#c8102e,#e87ba4,#eb6834,#2a78d6,#1baf7a,#eda100,#008300,#4a3aa7" --mode light
# → CVD separation: PASS (ΔE adjacent minimum 24.2)
```

### Couche "mock" — comment brancher le futur backend Spring Boot

**Tout l'état applicatif passe par `core/services/mock-db.service.ts`**, un store en mémoire basé sur
des `signal()` Angular, initialisé avec des données de démonstration réalistes
(`mock-data.seed.ts`). Chaque service de domaine (`PartenaireService`, `DossierKycService`,
`CarteService`, `CredentialApiService`, `TransactionService`, ...) expose des méthodes qui :

- pour la **lecture** : renvoient des `computed()` dérivés du store (remplaçable par un flux HTTP +
  cache, ou par un WebSocket/SSE pour les données temps réel — voir `TransactionService.demarrerSimulationTempsReel()`
  qui simule aujourd'hui le flux temps réel EF-TRX-01 par un `interval()` RxJS) ;
- pour l'**écriture** : passent par `simulerAppel()` (`core/utils/latence.util.ts`), qui enveloppe une
  valeur dans un `Observable` avec un délai artificiel — **la signature est déjà celle d'un appel
  HTTP** (`Observable<T>`). Remplacer l'implémentation interne par `this.http.post<T>(...)` ne change
  aucune signature ni aucun composant appelant.

Points d'intégration prioritaires côté backend (voir cahier des charges, modules EF-XXX) :

| Service frontend | Endpoints Spring Boot à prévoir | Module CDC |
|---|---|---|
| `DossierKycService` | `POST /kyc`, `GET /kyc/{ref}`, `PATCH /kyc/{id}/statut` | EF-KYC |
| `PaiementService` | `POST /paiements`, `POST /paiements/sara/recu` | EF-PAY |
| `CarteService` | **Lecture seule** : `GET /cartes/{dossierId}` — l'activation a lieu dans AgentPortal (hors périmètre, §7.1) ; le backend ne fait que rapatrier l'état déjà activé (blocs 1/4 uniquement) | EF-CRT |
| `PartenaireService` | `POST /partenaires`, `PATCH /partenaires/{id}/statut` | EF-PRT |
| `CredentialApiService` | `POST /credentials`, `POST /credentials/{id}/rotation`, `DELETE /credentials/{id}` | EF-TOK |
| `TransactionService` | flux WebSocket/SSE `/ws/transactions` + `GET /transactions` | EF-TRX, ENF-SCA-06 |
| `DocumentService` | `POST /documents` (MinIO), tâche planifiée de rapatriement vers le NAS | EF-DOC |
| `NotificationService` | `POST /notifications`, file de messages asynchrone | EF-NOT |
| `DashboardService` / `MetriqueService` | agrégations serveur + métriques par service (ENF-SCA-02) | EF-REP |
| `JournalAuditService` | écriture **append-only**, jamais modifiable depuis le frontend | §12.3 |
| `AuthService` | SSO Active Directory (employés), JWT partenaire | EF-ADM-01 |

`environment.ts` n'existe pas encore volontairement : dès que le backend sera prêt, ajouter
`useMock: boolean` et brancher conditionnellement `HttpClient` dans chaque service, sans toucher aux
composants.

### Règle de sécurité PAN (EF-CRT-03)

`core/utils/pan.util.ts` — `genererPanActivation()` est la **seule** fonction qui manipule un PAN
complet, et seulement le temps de découper les blocs 1 et 4. Les blocs 2 et 3 ne sont jamais
assignés à une variable retournée, ne transitent dans aucun store, journal, `localStorage` ou cache.
Le modèle `Carte` (`core/models/carte.model.ts`) ne porte d'ailleurs aucun champ pour ces blocs :
leur absence est structurelle. Toute évolution de ce fichier doit faire l'objet d'une revue de code
dédiée, comme l'exige le cahier des charges (§12.1, §15.3).

### Rôles et cloisonnement

- **Employés Afriland** (`utilisateur_interne`) : admin / gestionnaire / agent / comptable / lecture
  seule — permissions définies dans `core/models/auth.model.ts` (`PERMISSIONS_PAR_ROLE_INTERNE`).
- **Partenaires** (`partenaire_admin` / `partenaire_operateur`) : ne voient que leurs propres dossiers
  et transactions — chaque lecture est filtrée par `partenaireId` dans les services (`parPartenaire()`),
  reproduisant le cloisonnement exigé par EF-PRT-06 / EF-GTW-03.
- Les gardes de route (`core/guards/`) vérifient à la fois la session et le profil/permission déclarés
  dans `data` de chaque route (`app.routes.ts`).

## Export Excel

`core/services/export-excel.service.ts` (SheetJS/`xlsx`, 100 % côté navigateur) est branché sur toutes
les listes concernées : dossiers KYC, transactions, partenaires, tokens, journal d'audit, documents
NAS, et la vue d'ensemble du tableau de bord (EF-REP-02).

## Limites connues de ce prototype

- Les données sont réinitialisées à chaque rechargement complet de page (pas de persistance réelle).
- Le flux "temps réel" est simulé par un minuteur local, pas par un vrai WebSocket/SSE serveur.
- Aucun test end-to-end automatisé n'est fourni (à ajouter lors du raccordement backend).
