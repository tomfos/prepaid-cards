import { Routes } from "@angular/router";
import { authGuard } from "./core/guards/auth.guard";
import { permissionGuard } from "./core/guards/permission.guard";

export const routes: Routes = [
  { path: "", pathMatch: "full", redirectTo: "connexion" },
  {
    path: "connexion",
    loadComponent: () => import("./features/auth/login/login").then((m) => m.Login),
  },
  {
    path: "acces-refuse",
    loadComponent: () => import("./features/auth/acces-refuse/acces-refuse").then((m) => m.AccesRefuse),
  },

  // ---- Parcours public (client final) — aucune authentification requise ----
  {
    path: "kyc",
    children: [
      { path: "", pathMatch: "full", redirectTo: "souscription" },
      {
        path: "souscription",
        loadComponent: () => import("./features/public-kyc/subscription/subscription").then((m) => m.Subscription),
      },
      {
        path: "paiement/:dossierId",
        loadComponent: () => import("./features/public-kyc/payment/payment").then((m) => m.Payment),
      },
      {
        path: "suivi",
        loadComponent: () => import("./features/public-kyc/tracking/tracking").then((m) => m.Tracking),
      },
    ],
  },

  // ---- Espace Banque (employés Active Directory) --------------------------
  {
    path: "banque",
    loadComponent: () => import("./features/bank/shell/bank-shell").then((m) => m.BankShell),
    canActivate: [authGuard, permissionGuard],
    data: { profils: ["utilisateur_interne"] },
    children: [
      { path: "", pathMatch: "full", redirectTo: "tableau-de-bord" },
      {
        path: "tableau-de-bord",
        loadComponent: () => import("./features/bank/dashboard/dashboard").then((m) => m.Dashboard),
      },
      {
        path: "dossiers-kyc",
        loadComponent: () => import("./features/bank/kyc-dossiers/kyc-dossiers-list").then((m) => m.KycDossiersList),
      },
      {
        path: "dossiers-kyc/:id",
        loadComponent: () => import("./features/bank/kyc-dossiers/kyc-dossier-detail").then((m) => m.KycDossierDetail),
      },
      {
        path: "partenaires",
        loadComponent: () => import("./features/bank/partners/partners-list").then((m) => m.PartnersList),
      },
      {
        path: "partenaires/nouveau",
        loadComponent: () => import("./features/bank/partners/partner-create").then((m) => m.PartnerCreate),
        data: { permission: "partenaire.gerer" },
      },
      {
        path: "partenaires/:id",
        loadComponent: () => import("./features/bank/partners/partner-detail").then((m) => m.PartnerDetail),
      },
      {
        path: "tokens",
        loadComponent: () => import("./features/bank/tokens/tokens").then((m) => m.Tokens),
      },
      {
        path: "transactions",
        loadComponent: () => import("./features/bank/transactions/transactions").then((m) => m.TransactionsPage),
      },
      {
        path: "notifications",
        loadComponent: () => import("./features/bank/notifications/notifications-center").then((m) => m.NotificationsCenter),
      },
      {
        path: "utilisateurs",
        loadComponent: () => import("./features/bank/users-roles/users-roles").then((m) => m.UsersRoles),
      },
      {
        path: "audit",
        loadComponent: () => import("./features/bank/audit-trail/audit-trail").then((m) => m.AuditTrail),
        data: { permission: "audit.consulter" },
      },
      {
        path: "parametres",
        loadComponent: () => import("./features/bank/settings/bank-settings").then((m) => m.BankSettings),
        data: { permission: "parametre.gerer" },
      },
    ],
  },

  // ---- Espace Partenaire (FinTech / EMF) -----------------------------------
  {
    path: "partenaire",
    loadComponent: () => import("./features/partner/shell/partner-shell").then((m) => m.PartnerShell),
    canActivate: [authGuard, permissionGuard],
    data: { profils: ["partenaire_admin", "partenaire_operateur"] },
    children: [
      { path: "", pathMatch: "full", redirectTo: "tableau-de-bord" },
      {
        path: "tableau-de-bord",
        loadComponent: () => import("./features/partner/dashboard/partner-dashboard").then((m) => m.PartnerDashboard),
      },
      {
        path: "dossiers-kyc",
        loadComponent: () => import("./features/partner/my-dossiers/my-dossiers").then((m) => m.MyDossiers),
      },
      {
        path: "commandes",
        loadComponent: () => import("./features/partner/card-orders/card-orders").then((m) => m.CardOrders),
      },
      {
        path: "transactions",
        loadComponent: () => import("./features/partner/transactions/partner-transactions").then((m) => m.PartnerTransactions),
      },
      {
        path: "tokens",
        loadComponent: () => import("./features/partner/tokens/partner-tokens").then((m) => m.PartnerTokens),
      },
      {
        path: "utilisateurs",
        loadComponent: () => import("./features/partner/users/partner-users").then((m) => m.PartnerUsers),
        data: { permission: "utilisateur.gerer" },
      },
      {
        path: "parametres",
        loadComponent: () => import("./features/partner/settings/partner-settings").then((m) => m.PartnerSettings),
      },
    ],
  },

  { path: "**", redirectTo: "connexion" },
];
