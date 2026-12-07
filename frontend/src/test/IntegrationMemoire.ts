import { ErreurApi } from "../commun/domaine/erreur/ErreursApi";
import type { FichierTelecharge } from "../commun/domaine/modele/FichierTelecharge";
import type { IntegrationGateway } from "../integration/application/port/IntegrationGateway";
import type {
  Connecteur, DemandeReprise, DescriptionCsv, Ecouteur, InstallationEmettrice, LigneRejetee, LotMigration, MessageEnException,
  NatureReprise, NouveauConnecteur, PageExceptions, PageLots, PageRejets, PageReprises, Reprise,
} from "../integration/domaine/modele/Integration";
import { CHAMPS_REPRISE_REQUIS, exigeTypeIdentifiant } from "../integration/domaine/regle/descriptionReprise";

/** Doublure en mémoire : mêmes refus que l'API (400 par champ, 409) ; exceptions paginées par deux. */
/** Jour de la doublure : une date « depuis » postérieure est refusée comme par le serveur (ST-52, CA-3). */
const AUJOURDHUI_REPRISE = "2026-12-05";

/** Refus du serveur simulés : type d'identifiant, colonne obligatoire, fichier vide, date « depuis » future (ST-47 à ST-52). */
function erreursReprise(nature: NatureReprise, demande: DemandeReprise): readonly { champ: string; code: string }[] {
  const premiere = CHAMPS_REPRISE_REQUIS[nature][0] ?? "IDENTIFIANT";
  return [
    ...(exigeTypeIdentifiant(nature) && demande.typeIdentifiant === ""
      ? [{ champ: "typeIdentifiant", code: "integration.reprise.type-identifiant-inconnu" }] : []),
    ...(demande.description !== null && demande.description.colonnes[premiere] === undefined
      ? [{ champ: "description.colonnes", code: "integration.reprise.colonne-requise" }] : []),
    ...(demande.contenu === "" ? [{ champ: "contenu", code: "integration.reprise.vide" }] : []),
    ...(demande.depuis !== null && demande.depuis > AUJOURDHUI_REPRISE ? [{ champ: "depuis", code: "integration.reprise.depuis-future" }] : []),
  ];
}

export class IntegrationMemoire implements IntegrationGateway {
  private connecteurs: Connecteur[];
  private compteur = 0;

  constructor(connecteurs: readonly Connecteur[] = [], private readonly exceptions: readonly MessageEnException[] = [],
    private readonly installations: readonly InstallationEmettrice[] = [], private readonly types: readonly string[] = []) {
    this.connecteurs = [...connecteurs];
  }

  listerConnecteurs(): Promise<readonly Connecteur[]> {
    return Promise.resolve([...this.connecteurs]);
  }

  creerConnecteur(nouveau: NouveauConnecteur): Promise<string> {
    const erreurs = [
      ...(/^[A-Z0-9][A-Z0-9_-]{0,29}$/.test(nouveau.code) ? [] : [{ champ: "code", code: "integration.connecteur.code-invalide" }]),
      ...(nouveau.installationId === "" ? [{ champ: "installationId", code: "integration.connecteur.installation-inconnue" }] : []),
    ];
    if (erreurs.length > 0) return Promise.reject(new ErreurApi(400, "commun.validation.invalide", erreurs));
    if (this.connecteurs.some((connecteur) => connecteur.code === nouveau.code)) {
      return Promise.reject(new ErreurApi(409, "integration.connecteur.code-deja-utilise"));
    }
    this.compteur += 1;
    const id = `c-${String(this.compteur)}`;
    this.connecteurs.push({ id, code: nouveau.code, nom: nouveau.nom, systemeSource: nouveau.systemeSource,
      installationId: nouveau.installationId, typeDossier: nouveau.typeDossier,
      typeProvincial: nouveau.typeProvincial === "" ? null : nouveau.typeProvincial,
      estInstallationParMessage: nouveau.estInstallationParMessage, estActif: true });
    return Promise.resolve(id);
  }

  changerEtat(id: string, actif: boolean): Promise<void> {
    this.connecteurs = this.connecteurs.map((connecteur) => (connecteur.id === id ? { ...connecteur, estActif: actif } : connecteur));
    return Promise.resolve();
  }

  listerExceptions(page: number): Promise<PageExceptions> {
    return Promise.resolve({ elements: this.exceptions.slice((page - 1) * 2, page * 2), page,
      totalPages: Math.ceil(this.exceptions.length / 2), total: this.exceptions.length });
  }

  listerInstallations(): Promise<readonly InstallationEmettrice[]> {
    return Promise.resolve(this.installations);
  }

  listerTypesIdentifiant(): Promise<readonly string[]> {
    return Promise.resolve(this.types);
  }

  /** Lots chargés (ST-10) : un message par ligne commençant par MSH ; un message sans « ADT » est rejeté comme illisible. */
  lots: LotMigration[] = [];
  /** Écouteurs MLLP déclarés (ST-15) ; aucun par défaut, comme une installation sans MLLP. */
  ecouteurs: Ecouteur[] = [];

  /** Dernière description de CSV reçue (ST-29). */
  derniereDescription: DescriptionCsv | null = null;
  /** Dernier contenu reçu, tel que décodé par le navigateur. */
  derniereContenu = "";

  chargerLot(connecteur: string, contenu: string, csv: DescriptionCsv | null): Promise<LotMigration> {
    this.derniereDescription = csv;
    this.derniereContenu = contenu;
    if (csv !== null && csv.colonnes.EVENEMENT === undefined) {
      return Promise.reject(new ErreurApi(400, "commun.validation.invalide", [{ champ: "description.colonnes", code: "integration.csv.colonne-requise" }]));
    }
    const lignes = contenu.split(/[\r\n]+/).filter((ligne) => ligne !== "");
    const messages = csv === null ? lignes.filter((ligne) => ligne.startsWith("MSH")) : lignes.slice(1).map((ligne) => `MSH ADT ${ligne}`);
    if (messages.length === 0) return Promise.reject(new ErreurApi(400, "commun.validation.invalide", [{ champ: "contenu", code: "integration.lot.vide" }]));
    const rejetes = messages.filter((message) => !message.includes("ADT"));
    const lot: LotMigration = { id: `l-${String(this.lots.length + 1)}`, connecteur, chargeLe: "2026-11-18T13:00:00Z", lus: messages.length,
      traites: messages.length - rejetes.length, sansEffet: 0, doublons: 0, rejetes: rejetes.length,
      tauxRejet: Math.round((rejetes.length * 10000) / messages.length) / 100,
      causes: rejetes.length === 0 ? [] : [{ code: "integration.message.illisible", nombre: rejetes.length, echantillons: ["sans-controle"] }] };
    this.lots.unshift(lot);
    return Promise.resolve(lot);
  }

  /** Simule un refus de lecture des rapports de lots. */
  estLotsRefuses = false;

  listerLots(page: number): Promise<PageLots> {
    if (this.estLotsRefuses) return Promise.reject(new ErreurApi(403, "commun.securite.acces-refuse"));
    return Promise.resolve({ elements: this.lots.slice((page - 1) * 20, page * 20), page, totalPages: Math.ceil(this.lots.length / 20),
      total: this.lots.length });
  }

  listerEcouteurs(): Promise<readonly Ecouteur[]> {
    return Promise.resolve([...this.ecouteurs]);
  }

  /** Reprises effectuées (ST-47), de la plus récente à la plus ancienne, avec leurs lignes rejetées. */
  reprises: Reprise[] = [];
  private readonly rejetsParReprise = new Map<string, LigneRejetee[]>();
  private readonly lignesReprises = new Map<string, string[]>();
  /** Dernière demande de reprise reçue (ST-47) et sa nature (ST-48). */
  derniereReprise: DemandeReprise | null = null;
  derniereNature: NatureReprise | null = null;
  /** Natures dont le gabarit a été demandé (ST-48). */
  readonly gabaritsDemandes: NatureReprise[] = [];
  /** Simule un refus de lecture des reprises et du gabarit. */
  estRepriseRefusee = false;

  telechargerGabaritReprise(nature: NatureReprise): Promise<FichierTelecharge> {
    if (this.estRepriseRefusee) return Promise.reject(new ErreurApi(403, "commun.securite.acces-refuse"));
    this.gabaritsDemandes.push(nature);
    return Promise.resolve({ nom: "gabarit-reprise-portages.csv", contenu: new Blob(["identifiant,agent,debut,fin,motif_fin\r\n"]) });
  }

  /**
   * Une ligne par donnée reprise après l'en-tête ; une ligne contenant « INCONNU » est rejetée comme patient introuvable, une ligne déjà reprise
   * (même texte) est un doublon. Mêmes refus que l'API : type d'identifiant (sauf éclosions, ST-50), première colonne obligatoire,
   * fichier vide.
   */
  reprendre(nature: NatureReprise, demande: DemandeReprise): Promise<Reprise> {
    this.derniereReprise = demande;
    this.derniereNature = nature;
    const erreurs = erreursReprise(nature, demande);
    if (erreurs.length > 0) return Promise.reject(new ErreurApi(400, "commun.validation.invalide", erreurs));
    const lignes = demande.contenu.split(/\r?\n/).slice(1).filter((ligne) => ligne !== "");
    const dejaReprises = new Set(this.reprises.flatMap((reprise) => this.lignesReprises.get(reprise.id) ?? []));
    const rejets = lignes.flatMap((ligne, index) => (ligne.includes("INCONNU")
      ? [{ ligne: index + 2, code: "integration.reprise.patient-introuvable" }] : []));
    const acceptees = lignes.filter((ligne) => !ligne.includes("INCONNU"));
    const doublons = acceptees.filter((ligne) => dejaReprises.has(ligne)).length;
    const reprise: Reprise = { id: `r-${String(this.reprises.length + 1)}`, nature, chargeLe: "2026-12-05T14:00:00Z",
      depuis: demande.depuis ?? "2024-12-05", agents: [...demande.agents].map((code) => code.toUpperCase()).sort(),
      lues: lignes.length, reprises: acceptees.length - doublons, horsProfondeur: 0, doublons, rejetees: rejets.length,
      tauxRejet: Math.round((rejets.length * 10000) / Math.max(lignes.length, 1)) / 100 };
    this.reprises.unshift(reprise);
    this.rejetsParReprise.set(reprise.id, rejets);
    this.lignesReprises.set(reprise.id, acceptees);
    return Promise.resolve(reprise);
  }

  listerReprises(page: number): Promise<PageReprises> {
    if (this.estRepriseRefusee) return Promise.reject(new ErreurApi(403, "commun.securite.acces-refuse"));
    return Promise.resolve({ elements: this.reprises.slice((page - 1) * 20, page * 20), page,
      totalPages: Math.ceil(this.reprises.length / 20), total: this.reprises.length });
  }

  /** Lignes rejetées paginées par deux, pour exercer la pagination ; reprise inconnue : 404 comme l'API. */
  listerRejetsReprise(reprise: string, page: number): Promise<PageRejets> {
    const rejets = this.rejetsParReprise.get(reprise);
    if (rejets === undefined) return Promise.reject(new ErreurApi(404, "integration.reprise.introuvable"));
    return Promise.resolve({ elements: rejets.slice((page - 1) * 2, page * 2), page, totalPages: Math.ceil(rejets.length / 2),
      total: rejets.length });
  }
}

