import {
  Carte,
  Client,
  CommandeCartes,
  CredentialApi,
  DocumentKYC,
  DossierKYC,
  GabaritNotification,
  JournalAudit,
  MoyenPaiement,
  Notification,
  Paiement,
  Partenaire,
  RoleInterne,
  Transaction,
  UtilisateurInterne,
  UtilisateurPartenaire,
} from "../models";
import { genererPanActivation } from "../utils/pan.util";
import { creerUtilsAleatoires } from "../utils/seeded-random.util";
import { isoIlYA, isoIlYAJours } from "../utils/date.util";

const rnd = creerUtilsAleatoires(20260708);

const PRENOMS = [
  "Cécile", "Jean", "Marie", "Paul", "Ange", "Brice", "Solange", "Hervé",
  "Larissa", "Christian", "Estelle", "Junior", "Flore", "Achille", "Nadège",
  "Roméo", "Carine", "Yannick", "Judith", "Franck", "Aurélie", "Steve",
  "Belinda", "Landry", "Vanessa", "Cédric", "Pulchérie", "Arnaud", "Divine", "Boris",
];
const NOMS = [
  "Mvondo", "Nkolo", "Ateba", "Belinga", "Fouda", "Ekotto", "Owona", "Essomba",
  "Mballa", "Ngo Bilong", "Onana", "Abena", "Talla", "Njoya", "Fotso", "Kamga",
  "Wandji", "Tchoumi", "Biya", "Eyenga", "Mengue", "Ondoa", "Bella", "Etoundi",
];
const VILLES = ["Yaoundé", "Douala", "Bafoussam", "Garoua", "Bamenda", "Maroua", "Ngaoundéré", "Bertoua", "Ebolowa", "Kribi"];

function genererCNI(): string {
  return `${rnd.entier(100000, 999999)}${rnd.parmi(["A", "B", "C", "D"])}`;
}
function genererTelephone(): string {
  return `+237 6${rnd.entier(50, 99)} ${rnd.entier(100, 999)} ${rnd.entier(100, 999)}`;
}
function slug(texte: string): string {
  return texte
    .normalize("NFD")
    .replace(new RegExp("[\\u0300-\\u036f]", "g"), "")
    .toLowerCase()
    .replace(/[^a-z0-9]+/g, ".");
}

// ---------------------------------------------------------------------------
// PARTENAIRES — mix agences, direction banque, EMF et FinTech (cahier §4, §8)
// ---------------------------------------------------------------------------
export const PARTENAIRES_SEED: Partenaire[] = [
  {
    id: "PRT-AFB-BANQUE",
    nom: "Afriland First Bank",
    raisonSociale: "Afriland First Bank S.A. — Direction de la Monétique",
    type: "Banque",
    categorie: "interne",
    contact: { nomContact: "Direction Monétique", emailContact: "monetique@afrilandfirstbank.com", telephoneContact: "+237 222 23 40 40" },
    statut: "actif",
    dateOnboarding: isoIlYAJours(720),
    modeIntegration: "cle_en_main",
    codePartenaire: "AFB_BANQUE",
    couleurMarque: "#c8102e",
  },
  {
    id: "PRT-AGENCE-YAO",
    nom: "Agence Yaoundé Centre",
    raisonSociale: "Afriland First Bank — Agence Yaoundé Centre",
    type: "Agence",
    categorie: "interne",
    contact: { nomContact: "Chef d'agence — Yaoundé Centre", emailContact: "agence.yaounde.centre@afrilandfirstbank.com", telephoneContact: "+237 222 22 11 02" },
    statut: "actif",
    dateOnboarding: isoIlYAJours(680),
    modeIntegration: "cle_en_main",
    codePartenaire: "AGENCE_YAO_CTR",
  },
  {
    id: "PRT-AGENCE-DLA",
    nom: "Agence Douala Akwa",
    raisonSociale: "Afriland First Bank — Agence Douala Akwa",
    type: "Agence",
    categorie: "interne",
    contact: { nomContact: "Chef d'agence — Douala Akwa", emailContact: "agence.douala.akwa@afrilandfirstbank.com", telephoneContact: "+237 233 42 77 18" },
    statut: "actif",
    dateOnboarding: isoIlYAJours(680),
    modeIntegration: "cle_en_main",
    codePartenaire: "AGENCE_DLA_AKW",
  },
  {
    id: "PRT-CAMCCUL",
    nom: "CamCCUL",
    raisonSociale: "Cameroon Cooperative Credit Union League (CamCCUL)",
    type: "EMF",
    categorie: "externe",
    contact: { nomContact: "Ngu Patrick Fon", emailContact: "partenariats@camccul.cm", telephoneContact: "+237 233 36 14 27" },
    statut: "actif",
    dateOnboarding: isoIlYAJours(410),
    modeIntegration: "api",
    codePartenaire: "CAMCCUL",
  },
  {
    id: "PRT-ADVANS",
    nom: "Advans Cameroun",
    raisonSociale: "Advans Cameroun S.A.",
    type: "EMF",
    categorie: "externe",
    contact: { nomContact: "Sandrine Ateba Owona", emailContact: "digital@advanscameroun.com", telephoneContact: "+237 233 43 12 09" },
    statut: "actif",
    dateOnboarding: isoIlYAJours(365),
    modeIntegration: "api",
    codePartenaire: "ADVANS_CM",
  },
  {
    id: "PRT-PAYNOVA",
    nom: "PayNova",
    raisonSociale: "PayNova Technologies SAS",
    type: "FinTech",
    categorie: "externe",
    contact: { nomContact: "Christian Fotso", emailContact: "tech@paynova.africa", telephoneContact: "+237 690 11 22 33" },
    statut: "actif",
    dateOnboarding: isoIlYAJours(210),
    modeIntegration: "api",
    codePartenaire: "PAYNOVA",
  },
  {
    id: "PRT-MONEYFUSION",
    nom: "MoneyFusion",
    raisonSociale: "MoneyFusion SARL",
    type: "FinTech",
    categorie: "externe",
    contact: { nomContact: "Aurélie Mengue", emailContact: "contact@moneyfusion.cm", telephoneContact: "+237 677 44 55 66" },
    statut: "suspendu",
    dateOnboarding: isoIlYAJours(150),
    modeIntegration: "cle_en_main",
    lienPlateforme: "esign.afbdei.com/MONEYFUSION",
    codePartenaire: "MONEYFUSION",
  },
];

// ---------------------------------------------------------------------------
// UTILISATEURS INTERNES (Active Directory)
// ---------------------------------------------------------------------------
const ROLES_SEED: { role: RoleInterne; nom: string; prenom: string }[] = [
  { role: "admin", nom: "Mvondo", prenom: "Cécile" },
  { role: "admin", nom: "Etoundi", prenom: "Paul" },
  { role: "gestionnaire", nom: "Belinga", prenom: "Solange" },
  { role: "gestionnaire", nom: "Fouda", prenom: "Hervé" },
  { role: "gestionnaire", nom: "Ateba", prenom: "Larissa" },
  { role: "agent", nom: "Kamga", prenom: "Junior" },
  { role: "agent", nom: "Talla", prenom: "Flore" },
  { role: "agent", nom: "Njoya", prenom: "Achille" },
  { role: "comptable", nom: "Ondoa", prenom: "Nadège" },
  { role: "lecture_seule", nom: "Biya", prenom: "Roméo" },
];

export const UTILISATEURS_INTERNES_SEED: UtilisateurInterne[] = ROLES_SEED.map((u, i) => ({
  id: `UI-${String(i + 1).padStart(3, "0")}`,
  nom: u.nom,
  identifiantAD: `${slug(u.prenom)}.${slug(u.nom)}`,
  email: `${slug(u.prenom)}.${slug(u.nom)}@afrilandfirstbank.com`,
  role: u.role,
  actif: true,
  agenceOuDirection: u.role === "agent" ? rnd.parmi(["Agence Yaoundé Centre", "Agence Douala Akwa"]) : "Direction de la Monétique",
  dateCreation: isoIlYAJours(rnd.entier(60, 700)),
  dernierAcces: isoIlYA(rnd.entier(5, 4000)),
}));

// ---------------------------------------------------------------------------
// CLIENTS
// ---------------------------------------------------------------------------
const NB_CLIENTS = 64;
export const CLIENTS_SEED: Client[] = Array.from({ length: NB_CLIENTS }, (_, i) => {
  const prenom = rnd.parmi(PRENOMS);
  const nom = rnd.parmi(NOMS);
  return {
    id: `CLI-${String(i + 1).padStart(4, "0")}`,
    nom,
    prenom,
    numeroCNI: genererCNI(),
    telephone: genererTelephone(),
    email: `${slug(prenom)}.${slug(nom)}${i}@gmail.com`,
    dateCreation: isoIlYAJours(rnd.entier(1, 400)),
  };
});

// ---------------------------------------------------------------------------
// DOSSIERS KYC + DOCUMENTS + PAIEMENTS + CARTES
// ---------------------------------------------------------------------------
const PARTENAIRES_ACTIFS_POUR_VENTE = PARTENAIRES_SEED.filter((p) => p.statut !== "supprime");
const MOYENS: MoyenPaiement[] = ["OM", "MoMo", "SARA"];
const PONDERATION_STATUT = { soumis: 14, paye: 22, active: 58, rejete: 6 };

export const DOSSIERS_KYC_SEED: DossierKYC[] = [];
export const DOCUMENTS_SEED: DocumentKYC[] = [];
export const PAIEMENTS_SEED: Paiement[] = [];
export const CARTES_SEED: Carte[] = [];

let compteurDossier = 1;
for (const client of CLIENTS_SEED) {
  const partenaire = rnd.parmi(PARTENAIRES_ACTIFS_POUR_VENTE);
  const canal = partenaire.categorie === "interne"
    ? (partenaire.type === "Banque" ? "banque" : "agence")
    : partenaire.type;
  const idx = rnd.ponderePar(Object.values(PONDERATION_STATUT));
  const statut = (Object.keys(PONDERATION_STATUT) as (keyof typeof PONDERATION_STATUT)[])[idx];
  const dossierId = `DOS-${String(compteurDossier).padStart(4, "0")}`;
  const dateSoumission = isoIlYAJours(rnd.entier(0, 340));
  const reference = `KYC-${new Date(dateSoumission).getFullYear()}-${String(compteurDossier).padStart(6, "0")}`;

  const documentIds: string[] = [];
  const typesDoc: DocumentKYC["type"][] = ["selfie", "cni_recto", "cni_verso"];
  typesDoc.forEach((type, di) => {
    const docId = `DOC-${dossierId}-${di}`;
    DOCUMENTS_SEED.push({
      id: docId,
      dossierId,
      type,
      uriMinIO: `s3://kyc-${partenaire.codePartenaire.toLowerCase()}/${new Date(dateSoumission).getFullYear()}/${String(new Date(dateSoumission).getMonth() + 1).padStart(2, "0")}/${reference}/${type}.jpg`,
      referenceNAS: statut === "active" || statut === "paye" ? `/mnt/nas/kyc/${partenaire.codePartenaire.toLowerCase()}/${new Date(dateSoumission).getFullYear()}/${String(new Date(dateSoumission).getMonth() + 1).padStart(2, "0")}/${reference}/${type}.jpg` : undefined,
      empreinte: `sha256:${crypto.randomUUID().replace(/-/g, "").slice(0, 40)}`,
      statutRapatriement: statut === "active" ? "rapatrie" : rnd.booleen(0.5) ? "en_attente" : "en_attente",
      dateDepot: dateSoumission,
      dateRapatriement: statut === "active" ? isoIlYAJours(rnd.entier(0, 30)) : undefined,
      tailleKo: rnd.entier(180, 2200),
      bucket: `kyc-${partenaire.codePartenaire.toLowerCase()}`,
    });
    documentIds.push(docId);
  });

  let paiementId: string | undefined;
  if (statut === "paye" || statut === "active") {
    paiementId = `PAY-${dossierId}`;
    PAIEMENTS_SEED.push({
      id: paiementId,
      dossierId,
      montant: rnd.parmi([5000, 7500, 10000, 15000, 25000]),
      devise: "XAF",
      moyen: rnd.parmi(MOYENS),
      statut: "valide",
      referenceRecu: `RCU-${dossierId}`,
      dateCreation: dateSoumission,
      dateValidation: isoIlYAJours(rnd.entier(0, 30)),
    });
  }

  let carteId: string | undefined;
  if (statut === "active") {
    const { panBloc1, panBloc4 } = genererPanActivation();
    carteId = `CRT-${dossierId}`;
    CARTES_SEED.push({
      id: carteId,
      panBloc1,
      panBloc4,
      statut: "activee",
      dossierId,
      // Référence libre vers l'agent AgentPortal externe ayant activé la carte (hors périmètre de notre plateforme).
      referenceAgentExterne: `AGP-${rnd.entier(1000, 9999)}`,
      dateActivation: isoIlYAJours(rnd.entier(0, 25)),
    });
  }

  DOSSIERS_KYC_SEED.push({
    id: dossierId,
    reference,
    clientId: client.id,
    partenaireId: partenaire.id,
    canalOrigine: canal as DossierKYC["canalOrigine"],
    statut,
    dateSoumission,
    documentIds,
    paiementId,
    carteId,
    motifRejet: statut === "rejete" ? rnd.parmi(["CNI illisible", "Selfie non conforme (visage non visible)", "Informations incohérentes avec la CNI"]) : undefined,
    historique: [
      { statut: "soumis", horodatage: dateSoumission, auteur: `${client.prenom} ${client.nom}` },
      ...(statut === "paye" || statut === "active" ? [{ statut: "paye" as const, horodatage: isoIlYAJours(rnd.entier(0, 200)), auteur: "Service Paiement" }] : []),
      ...(statut === "active" ? [{ statut: "active" as const, horodatage: isoIlYAJours(rnd.entier(0, 25)), auteur: "Agent activateur" }] : []),
      ...(statut === "rejete" ? [{ statut: "rejete" as const, horodatage: isoIlYAJours(rnd.entier(0, 200)), auteur: rnd.parmi(UTILISATEURS_INTERNES_SEED.filter((u) => u.role === "gestionnaire")).nom }] : []),
    ],
  });
  compteurDossier++;
}

// ---------------------------------------------------------------------------
// COMMANDES DE CARTES
// ---------------------------------------------------------------------------
export const COMMANDES_CARTES_SEED: CommandeCartes[] = PARTENAIRES_ACTIFS_POUR_VENTE
  .filter((p) => p.categorie === "externe" || p.type === "Agence")
  .flatMap((p, i) => {
    const nb = rnd.entier(1, 2);
    return Array.from({ length: nb }, (_, j) => {
      const quantite = rnd.parmi([1000, 2000, 5000, 10000, 20000]);
      const vendue = Math.round(quantite * rnd.valeur() * 0.6);
      return {
        id: `CMD-${p.codePartenaire}-${i}-${j}`,
        partenaireId: p.id,
        quantite,
        dateCommande: isoIlYAJours(rnd.entier(10, 400)),
        statut: rnd.booleen(0.85) ? "livree" : ("en_cours" as const),
        quantiteVendue: vendue,
        quantiteActivee: Math.round(vendue * rnd.valeur() * 0.8),
      };
    });
  });

// ---------------------------------------------------------------------------
// TRANSACTIONS — flux gateway (échantillon 30 derniers jours, alimente EF-TRX)
// ---------------------------------------------------------------------------
const NB_TRANSACTIONS = 260;
export const TRANSACTIONS_SEED: Transaction[] = Array.from({ length: NB_TRANSACTIONS }, (_, i) => {
  const partenaire = rnd.parmi(PARTENAIRES_ACTIFS_POUR_VENTE);
  const statutIdx = rnd.ponderePar([78, 14, 8]);
  const statut = (["succes", "en_attente", "echec"] as const)[statutIdx];
  const dossier = rnd.booleen(0.85) ? rnd.parmi(DOSSIERS_KYC_SEED.filter((d) => d.partenaireId === partenaire.id)) : undefined;
  return {
    id: `TX-${String(i + 1).padStart(5, "0")}`,
    reference: `TRX-${crypto.randomUUID().slice(0, 6).toUpperCase()}`,
    partenaireId: partenaire.id,
    dossierId: dossier?.id,
    payeur: dossier ? (() => {
      const c = CLIENTS_SEED.find((c) => c.id === dossier.clientId);
      return c ? `${c.prenom} ${c.nom}` : undefined;
    })() : undefined,
    montant: rnd.parmi([5000, 7500, 10000, 15000, 20000, 25000, 30000]),
    devise: "XAF",
    moyen: rnd.parmi(MOYENS),
    statut,
    horodatage: isoIlYAJours(rnd.valeur() * 30),
  };
}).sort((a, b) => new Date(b.horodatage).getTime() - new Date(a.horodatage).getTime());

// ---------------------------------------------------------------------------
// CREDENTIALS API — partenaires externes (mode API) + banque
// ---------------------------------------------------------------------------
export const CREDENTIALS_API_SEED: CredentialApi[] = PARTENAIRES_SEED
  .filter((p) => p.modeIntegration === "api" || p.categorie === "interne")
  .map((p, i) => {
    const dateEmission = isoIlYAJours(rnd.entier(30, 400));
    const revoque = p.statut === "suspendu";
    return {
      id: `CRD-${p.codePartenaire}`,
      partenaireId: p.id,
      appId: `${p.codePartenaire}_${crypto.randomUUID().slice(0, 4).toUpperCase()}`,
      secretApercu: `sk_live_••••••••${crypto.randomUUID().slice(0, 4)}`,
      tokenApercu: `tok_••••••••${crypto.randomUUID().slice(0, 4)}`,
      dateEmission,
      dateExpiration: isoIlYAJours(-rnd.entier(10, 260)),
      dateRevocation: revoque ? isoIlYAJours(rnd.entier(1, 10)) : undefined,
      statut: revoque ? "revoque" : rnd.booleen(0.92) ? "actif" : "expire",
      derniereUtilisation: isoIlYA(rnd.entier(5, 2000)),
      environnement: "production",
    };
  });

// ---------------------------------------------------------------------------
// GABARITS DE NOTIFICATION (paramétrables, EF-NOT-04)
// ---------------------------------------------------------------------------
export const GABARITS_NOTIFICATION_SEED: GabaritNotification[] = [
  { id: "GAB-01", evenement: "dossier_soumis", canal: "email", sujet: "Votre dossier a bien été reçu", corps: "Bonjour {prenom}, votre dossier {reference} a été soumis avec succès. Nous vous informerons à chaque étape.", actif: true },
  { id: "GAB-02", evenement: "dossier_soumis", canal: "sms", corps: "Afriland First Bank : dossier {reference} bien reçu. Suivez son avancement sur la plateforme.", actif: true },
  { id: "GAB-04", evenement: "dossier_rejete", canal: "email", sujet: "Action requise sur votre dossier", corps: "Bonjour {prenom}, votre dossier {reference} nécessite une correction : {motif}.", actif: true },
  { id: "GAB-05", evenement: "paiement_recu", canal: "sms", corps: "Paiement de {montant} XAF confirmé pour le dossier {reference}. Merci.", actif: true },
  { id: "GAB-06", evenement: "recu_sara_a_verifier", canal: "in_app", corps: "Un reçu SARA a été déposé pour le dossier {reference} et attend vérification.", actif: true },
  { id: "GAB-07", evenement: "carte_activee", canal: "email", sujet: "Votre carte est activée !", corps: "Bonjour {prenom}, votre carte prépayée est désormais activée et prête à l'emploi.", actif: true },
  { id: "GAB-08", evenement: "carte_activee", canal: "sms", corps: "Votre carte Afriland est activée. Bienvenue !", actif: true },
  { id: "GAB-09", evenement: "commande_traitee", canal: "email", sujet: "Commande de cartes traitée", corps: "Votre commande de {quantite} cartes a été traitée et est disponible dans votre stock.", actif: true },
  { id: "GAB-10", evenement: "token_expiration", canal: "email", sujet: "Un de vos tokens API expire bientôt", corps: "Le token {appId} expirera le {date_expiration}. Pensez à le faire tourner.", actif: true },
  { id: "GAB-11", evenement: "token_revoque", canal: "in_app", corps: "Le token {appId} a été révoqué par un administrateur.", actif: true },
  { id: "GAB-12", evenement: "partenaire_suspendu", canal: "email", sujet: "Votre accès a été suspendu", corps: "Votre espace partenaire a été suspendu. Contactez votre référent Afriland First Bank.", actif: true },
  { id: "GAB-13", evenement: "echec_rapatriement", canal: "in_app", corps: "Échec du rapatriement vers le NAS pour le document {document_id}. Nouvelle tentative planifiée.", actif: true },
];

// ---------------------------------------------------------------------------
// NOTIFICATIONS (historique)
// ---------------------------------------------------------------------------
export const NOTIFICATIONS_SEED: Notification[] = Array.from({ length: 42 }, (_, i) => {
  const gabarit = rnd.parmi(GABARITS_NOTIFICATION_SEED);
  const dossier = rnd.parmi(DOSSIERS_KYC_SEED);
  const client = CLIENTS_SEED.find((c) => c.id === dossier.clientId)!;
  return {
    id: `NOT-${String(i + 1).padStart(4, "0")}`,
    destinataireId: client.id,
    destinataireType: "client" as const,
    destinataireNom: `${client.prenom} ${client.nom}`,
    canal: gabarit.canal,
    evenement: gabarit.evenement,
    message: gabarit.corps.replace("{prenom}", client.prenom).replace("{reference}", dossier.reference),
    statutEnvoi: (rnd.booleen(0.9) ? "envoyee" : rnd.booleen(0.5) ? "en_attente" : "echouee") as "envoyee" | "en_attente" | "echouee",
    horodatage: isoIlYAJours(rnd.valeur() * 60),
    lu: rnd.booleen(0.6),
  };
}).sort((a, b) => new Date(b.horodatage).getTime() - new Date(a.horodatage).getTime());

// ---------------------------------------------------------------------------
// JOURNAL D'AUDIT
// ---------------------------------------------------------------------------
const ACTIONS_AUDIT = [
  { action: "Validation dossier KYC", entite: "DOSSIER_KYC" },
  { action: "Activation de carte", entite: "CARTE" },
  { action: "Génération de token API", entite: "CREDENTIAL_API" },
  { action: "Rotation de token API", entite: "CREDENTIAL_API" },
  { action: "Révocation de token API", entite: "CREDENTIAL_API" },
  { action: "Suspension de partenaire", entite: "PARTENAIRE" },
  { action: "Export de données (Excel)", entite: "EXPORT" },
  { action: "Modification de paramètre", entite: "PARAMETRE" },
  { action: "Création de partenaire", entite: "PARTENAIRE" },
  { action: "Connexion Active Directory", entite: "UTILISATEUR_INTERNE" },
];
export const JOURNAL_AUDIT_SEED: JournalAudit[] = Array.from({ length: 70 }, (_, i) => {
  const a = rnd.parmi(ACTIONS_AUDIT);
  const acteur = rnd.parmi(UTILISATEURS_INTERNES_SEED);
  const partenaire = rnd.booleen(0.5) ? rnd.parmi(PARTENAIRES_SEED) : undefined;
  return {
    id: `AUD-${String(i + 1).padStart(5, "0")}`,
    acteurId: acteur.id,
    acteurNom: `${acteur.identifiantAD}`,
    acteurRole: acteur.role,
    action: a.action,
    entiteConcernee: a.entite,
    horodatage: isoIlYAJours(rnd.valeur() * 90),
    detail: `${a.action} effectuée par ${acteur.identifiantAD}${partenaire ? ` — partenaire concerné : ${partenaire.nom}` : ""}.`,
    partenaireId: partenaire?.id,
  };
}).sort((a, b) => new Date(b.horodatage).getTime() - new Date(a.horodatage).getTime());

// ---------------------------------------------------------------------------
// UTILISATEURS PARTENAIRE — un administrateur + un opérateur par partenaire externe
// ---------------------------------------------------------------------------
export const UTILISATEURS_PARTENAIRE_SEED: UtilisateurPartenaire[] = PARTENAIRES_SEED
  .filter((p) => p.categorie === "externe")
  .flatMap((p) => [
    {
      id: `UP-${p.codePartenaire}-ADMIN`,
      partenaireId: p.id,
      nom: p.contact.nomContact,
      email: p.contact.emailContact,
      role: "partenaire_admin" as const,
      actif: p.statut !== "supprime",
      dateInvitation: p.dateOnboarding,
      dernierAcces: isoIlYA(rnd.entier(5, 3000)),
    },
    {
      id: `UP-${p.codePartenaire}-OPS`,
      partenaireId: p.id,
      nom: `Opérateur ${p.nom}`,
      email: `operateur@${slug(p.nom).replace(/\./g, "")}.cm`,
      role: "partenaire_operateur" as const,
      actif: p.statut !== "supprime",
      dateInvitation: p.dateOnboarding,
      dernierAcces: isoIlYA(rnd.entier(60, 6000)),
    },
  ]);

export const VILLES_SEED = VILLES;
