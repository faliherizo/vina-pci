/**
 * Déploiement d'un palier sur le serveur OVH (ADR 0057) : une suite d'étapes exécutées à distance. Les commandes ne sont formées
 * que de valeurs validées ici (répertoire, projet, version et images du manifeste) : aucune entrée libre n'atteint l'interpréteur
 * distant ; contenus et jeton passent par l'entrée standard.
 *
 * Le répertoire du palier garde la dernière version VALIDÉE (`valide/` : composition et images qui ont passé l'essai de fumée).
 * Son absence signe le premier déploiement. Toute étape en échec après la première écriture rétablit cette version ; les
 * migrations de schéma déjà appliquées ne sont pas défaites (restauration du vidage pris avant : docs/exploitation § 8).
 */
import { LivraisonRefusee } from "./paliers.mjs";
import { variablesImages } from "./manifeste.mjs";

const REPERTOIRE = /^(?:~\/|\/)?[A-Za-z0-9_][A-Za-z0-9_./-]*$/u;
const PROJET = /^[a-z0-9][a-z0-9-]{0,40}$/u;
const SERVEUR_REGISTRE = /^[a-z0-9.-]+(?::\d+)?$/u;
const UTILISATEUR_REGISTRE = /^[A-Za-z0-9_-]{1,39}$/u;
/** Délai d'attente de la santé des services (premier démarrage : migrations Liquibase, Keycloak). */
export const ATTENTE_SECONDES = 600;
/** Rétention des sauvegardes prises avant chaque déploiement. */
export const RETENTION_JOURS = 14;
/** Route de session de démonstration (ADR 0018) : hors profil local, elle ne doit pas exister (401 ou 404). */
const ROUTE_DEMONSTRATION = "/api/v1/developpement/profils";

/**
 * Fichiers de la composition transmis à chaque déploiement : le serveur exécute toujours ceux de la version livrée. Royaumes
 * Keycloak et amorçage de la démonstration : ST-64 (ADR 0058).
 */
export const FICHIERS = Object.freeze([
  "docker-compose.yml",
  "initdb/01-roles.sh",
  "keycloak/pci-plateforme-realm.json",
  "keycloak/pci-demo-realm.json",
  "amorcage/demonstration.sql",
]);
/** Ce que la version validée garde : la composition entière et les images. */
const COMPOSITION = Object.freeze(["docker-compose.yml", "initdb", "keycloak", "amorcage", ".env.images"]);

/** Paramètres du palier, validés avant toute connexion. */
export function palierOvh({ repertoire, projet }) {
  if (!REPERTOIRE.test(repertoire) || repertoire.includes("..")) throw new LivraisonRefusee(`Répertoire de palier invalide : ${repertoire}`);
  if (!PROJET.test(projet)) throw new LivraisonRefusee(`Projet Compose invalide : ${projet}`);
  return Object.freeze({ repertoire, projet });
}

function compose({ repertoire, projet }) {
  return `cd ${repertoire} && docker compose --env-file .env --env-file .env.images -p ${projet}`;
}

/**
 * Dépôt d'un fichier de la composition. `initdb/` et `keycloak/` sont montés dans des conteneurs d'un autre utilisateur (base,
 * Keycloak) : dossier 755 et fichier 644, quel que soit le masque de la session ; `amorcage/`, lu par l'hôte, suit la même règle
 * par uniformité. Aucun ne contient de secret (seul `.env` en porte, à la racine, jamais déposé).
 */
function deposer(repertoire, chemin) {
  const position = chemin.lastIndexOf("/");
  if (position < 0) return `cat > ${repertoire}/${chemin}`;
  const dossier = `${repertoire}/${chemin.slice(0, position)}`;
  return `mkdir -p ${dossier} && chmod 755 ${dossier} && cat > ${repertoire}/${chemin} && chmod 644 ${repertoire}/${chemin}`;
}

function basculer(palier) {
  return `${compose(palier)} up -d --no-build --remove-orphans --wait --wait-timeout ${ATTENTE_SECONDES}`;
}

/**
 * Sauvegarde de TOUTES les bases (PCI et Keycloak, rôles compris) avant toute écriture, avec la composition en place. Au premier
 * déploiement (aucune version validée) il n'y a rien à sauvegarder. Sinon la base est démarrée si besoin, et un vidage vide ou en
 * échec arrête le déploiement : aucune migration ne part sans sauvegarde. La purge n'a lieu qu'après un vidage réussi.
 */
export function etapeSauvegarde(palier, version) {
  const vidage = `sauvegardes/pci-${version}-$(date +%Y%m%d-%H%M%S).sql`;
  return {
    nom: "sauvegarde des bases",
    commande: `cd ${palier.repertoire} && if [ ! -d valide ]; then echo "Premier déploiement : aucune base à sauvegarder"; exit 0; fi`
      + ` && mkdir -p sauvegardes && vidage="${vidage}"`
      + ` && ${compose(palier)} up -d --no-build --wait --wait-timeout ${ATTENTE_SECONDES} postgres`
      + ` && docker compose --env-file .env --env-file .env.images -p ${palier.projet} exec -T postgres`
      + ` sh -c 'pg_dumpall -U "$POSTGRES_USER" --clean' > "$vidage"`
      + ` && test -s "$vidage" && gzip "$vidage"`
      + ` && find sauvegardes -name 'pci-*.sql.gz' -mtime +${RETENTION_JOURS} -delete`,
  };
}

/**
 * Tirage des images. Avec un accès au registre (jeton éphémère du job), la connexion se fait dans une configuration Docker
 * temporaire, effacée à la fin de la commande : aucun identifiant ne reste sur le serveur. Le jeton passe par l'entrée standard.
 */
export function etapeTirage(palier, acces) {
  if (acces === undefined) return { nom: "tirage des images", commande: `${compose(palier)} pull --quiet` };
  if (!SERVEUR_REGISTRE.test(acces.serveur)) throw new LivraisonRefusee(`Registre invalide : ${acces.serveur}`);
  if (!UTILISATEUR_REGISTRE.test(acces.utilisateur)) throw new LivraisonRefusee(`Utilisateur du registre invalide : ${acces.utilisateur}`);
  return {
    nom: "tirage des images",
    commande: `configuration=$(mktemp -d) && trap 'rm -rf "$configuration"' EXIT && export DOCKER_CONFIG="$configuration"`
      + ` && docker login ${acces.serveur} -u ${acces.utilisateur} --password-stdin >/dev/null && ${compose(palier)} pull --quiet`,
    entree: acces.jeton,
  };
}

/** Essai de fumée : client et API sains, et aucune route de session de démonstration (ADR 0018, CA-7). */
export function etapeFumee(palier) {
  return {
    nom: "essai de fumée",
    commande: `${compose(palier)} exec -T web wget -q -O /dev/null http://127.0.0.1:8080/sante`
      + ` && ${compose(palier)} exec -T web wget -q -O - http://api:8091/actuator/health | grep -q '"UP"'`
      + ` && ${compose(palier)} exec -T web sh -c 'wget -q -S -O /dev/null http://127.0.0.1:8080${ROUTE_DEMONSTRATION} 2>&1`
      + ` | grep -qE "HTTP/[0-9.]+ (401|404)"'`,
  };
}

/**
 * Amorçage de la démonstration (ST-64) : fournisseur d'identité du tenant fictif et rattachement de son compte, après les migrations
 * de l'API. Idempotent. Le domaine vient du .env du palier (validé à sa préparation) et n'atteint psql que comme variable citée.
 */
export function etapeAmorcage(palier) {
  return {
    nom: "amorçage de la démonstration",
    commande: `domaine=$(sed -n 's/^PCI_DOMAINE=//p' ${palier.repertoire}/.env) && test -n "$domaine"`
      + ` && ${compose(palier)} exec -T -e PCI_DOMAINE_AMORCAGE="$domaine" postgres`
      + ` sh -c 'psql -q -X -v ON_ERROR_STOP=1 -U "$POSTGRES_USER" -d "$POSTGRES_DB" -v domaine="$PCI_DOMAINE_AMORCAGE"'`
      + " < amorcage/demonstration.sql",
  };
}

/**
 * Comptes de démonstration des royaumes (ST-64 ; profils métier ST-67 ; comité d'évaluation de l'appel d'offres) : suffixes des variables `PCI_DEMO_MDP_*` du .env, que
 * les royaumes, la préparation du palier et la composition déclarent à l'identique (vérifié par les essais).
 */
export const COMPTES_DEMONSTRATION = Object.freeze(["OPERATEUR", "APPROBATRICE", "ADMINISTRATRICE", "CONSEILLERE", "GESTIONNAIRE",
  "PILOTE", "MICROBIOLOGISTE", "SUPERUTILISATEUR", "TI", "EVALUATIONA", "EVALUATIONB", "EVALUATIONC"]);
/** Royaumes du palier, importés en partie à chaque déploiement (ce qui manque seulement). */
const ROYAUMES = Object.freeze(["pci-plateforme", "pci-demo"]);
/**
 * Rôles ajoutés par une story à un compte qui existait déjà : l'import partiel ne touche pas un compte existant, ils lui sont donc
 * rendus un par un (ajout idempotent). ST-68 : billetterie de soutien de l'opérateur.
 */
export const ROLES_RATTRAPES = Object.freeze([
  Object.freeze({ royaume: "pci-plateforme", compte: "operateur-plateforme", roles: Object.freeze(["plateforme.soutien.lire", "plateforme.soutien.traiter"]) }),
]);
const KCADM = "/opt/keycloak/bin/kcadm.sh";
/** Configuration de session de kcadm, propre à l'exécution et effacée à sa fin. */
const CONFIG_KCADM = "--config /tmp/kcadm.config";
/** Connexion de kcadm avec l'administrateur d'amorçage, déjà dans l'environnement du conteneur Keycloak (ADR 0057). */
const CONNEXION_KCADM = `${KCADM} config credentials ${CONFIG_KCADM} --server http://127.0.0.1:8080/oidc --realm master`
  + ' --user "$KC_BOOTSTRAP_ADMIN_USERNAME" --password "$KC_BOOTSTRAP_ADMIN_PASSWORD" >/dev/null';

/** Sous-commande kcadm exécutée dans le conteneur Keycloak, configuration de session effacée quelle que soit l'issue. */
function kcadm(palier, sousCommande, options) {
  return `${compose(palier)} exec -T identite-oidc bash -c '${CONNEXION_KCADM} && ${KCADM} ${sousCommande} ${CONFIG_KCADM} ${options};`
    + " code=$?; rm -f /tmp/kcadm.config; exit $code'";
}

/**
 * Secrets de démonstration manquants ajoutés au .env (ST-67) : un palier préparé avant l'ajout d'un compte n'a pas sa variable,
 * dont l'absence ferait échouer toute commande Compose. Ajout seul : une ligne existante n'est jamais modifiée (un .env sans fin de
 * ligne en reçoit une avant l'ajout) ; aucune valeur n'est affichée.
 */
export function etapeSecretsDemonstration(palier) {
  const variables = COMPTES_DEMONSTRATION.map((compte) => `PCI_DEMO_MDP_${compte}`).join(" ");
  return {
    nom: "secrets de démonstration complétés",
    commande: `cd ${palier.repertoire} && { [ ! -s .env ] || [ -z "$(tail -c 1 .env)" ] || echo >> .env; }`
      + ` && for variable in ${variables}; do grep -q "^$variable=" .env && continue;`
      + ` mdp=$(openssl rand -hex 10) && test -n "$mdp" && printf '%s=%s\\n' "$variable" "$mdp" >> .env`
      + ` && echo "Secret ajouté : $variable" || exit 1; done`,
  };
}

/**
 * Comptes et rôles de démonstration manquants créés dans Keycloak (ST-67) : un royaume n'est importé qu'au premier démarrage.
 * Chaque royaume versionné est substitué sur l'hôte (domaine et mots de passe du .env, seulement s'ils sont de forme sûre) dans un
 * fichier privé effacé en sortie, puis importé en partie avec `ifResourceExists=SKIP` : rien d'existant n'est modifié (un mot de
 * passe changé à la console reste). Un gabarit resté non substitué arrête l'étape avant tout envoi.
 */
export function etapeComptesDemonstration(palier) {
  const imports = ROYAUMES.map((royaume) => `sed -f "$regles" keycloak/${royaume}-realm.json > "$fichier"`
    + ` && if grep -q '[$][{]PCI_' "$fichier"; then echo "Gabarit non substitué dans ${royaume}" >&2; exit 1; fi`
    + ` && ${kcadm(palier, "create partialImport", `-r ${royaume} -s ifResourceExists=SKIP -o --fields added,skipped -f -`)} < "$fichier"`);
  const rattrapages = ROLES_RATTRAPES.map(({ royaume, compte, roles }) => kcadm(palier, "add-roles",
    `-r ${royaume} --uusername ${compte} ${roles.map((role) => `--rolename ${role}`).join(" ")}`));
  return {
    nom: "comptes de démonstration",
    commande: `cd ${palier.repertoire} && umask 077 && regles=$(mktemp) && fichier=$(mktemp) && trap 'rm -f "$regles" "$fichier"' EXIT`
      + ` && sed -nE 's/^(PCI_DOMAINE|PCI_DEMO_MDP_[A-Z]+)=([A-Za-z0-9.-]+)$/s|[$][{]\\1[}]|\\2|g/p' .env > "$regles"`
      + ` && ${[...imports, ...rattrapages].join(" && ")}`,
  };
}

/** Politique OTP des royaumes (ST-73, ADR 0065) : TOTP RFC 6238, 6 chiffres, pas de 30 s, HMAC-SHA1, tolérance d'un pas. */
export const POLITIQUE_OTP = Object.freeze({ otpPolicyType: "totp", otpPolicyAlgorithm: "HmacSHA1", otpPolicyDigits: 6, otpPolicyPeriod: 30,
  otpPolicyLookAheadWindow: 1, otpPolicyCodeReusable: false });
/** Sous-flux des formulaires de connexion, où le code suit le mot de passe et le défi anti-robot (alias encodé pour l'URL). */
const FLUX_FORMULAIRES = "authentication/flows/pci-navigateur%20formulaires/executions";
/** Priorité de l'OTP dans le sous-flux, après le formulaire anti-robot (10), comme dans les royaumes versionnés. */
const PRIORITE_OTP = 20;
/** Exécutions attendues du sous-flux, dans l'ordre (sortie CSV de kcadm aplatie sur une ligne). */
const FLUX_ATTENDU = "pci-formulaire-connexion-anti-robot,REQUIRED auth-otp-form,REQUIRED ";

/**
 * Second facteur des royaumes déjà importés (ST-73, ADR 0065) : l'import partiel ne modifie ni un flux ni un réglage existant. Pour
 * chaque royaume : politique OTP posée, exécution « auth-otp-form » ajoutée au sous-flux des formulaires si elle manque, puis rendue
 * obligatoire à sa place (priorité 20), puis relu. Idempotente : rejouée, elle ne crée rien de plus et remet en ordre un état partiel
 * (le retour arrière des images ne défait pas la configuration de Keycloak, qui vit en base). Un compte sans OTP reçoit l'enrôlement à
 * sa prochaine connexion.
 */
export function etapeSecondFacteur(palier) {
  const politique = Object.entries(POLITIQUE_OTP).map(([cle, valeur]) => `-s ${cle}=${String(valeur)}`).join(" ");
  const parRoyaume = ROYAUMES.map((royaume) => [
    `k update realms/${royaume} ${politique}`,
    // Liste lue d'abord : si la lecture échoue, rien n'est créé à l'aveugle.
    `fournisseurs=$(k get ${FLUX_FORMULAIRES} -r ${royaume} --fields providerId --format csv --noquotes)`,
    `{ printf "%s\\n" "$fournisseurs" | grep -qx auth-otp-form || k create ${FLUX_FORMULAIRES}/execution -r ${royaume} -s provider=auth-otp-form; }`,
    `id=$(k get ${FLUX_FORMULAIRES} -r ${royaume} --fields id,providerId --format csv --noquotes | sed -n "s/,auth-otp-form$//p")`,
    'test -n "$id"',
    // Priorité explicite : sans elle, Keycloak 26.8 la remet à 0 et l'OTP passerait avant l'identification (formulaire anti-robot).
    `k update ${FLUX_FORMULAIRES} -r ${royaume} -b "{\\"id\\":\\"$id\\",\\"requirement\\":\\"REQUIRED\\",\\"priority\\":${PRIORITE_OTP}}"`,
    // Relecture : l'étape échoue si l'ordre ou l'exigence ne sont pas ceux des royaumes versionnés (jamais d'OTP désactivé en silence).
    `test "$(k get ${FLUX_FORMULAIRES} -r ${royaume} --fields providerId,requirement --format csv --noquotes | tr "\\n" " ")"`
      + ` = "${FLUX_ATTENDU}"`,
  ].join(" && ")).join(" && ");
  return {
    nom: "second facteur des royaumes",
    commande: `${compose(palier)} exec -T identite-oidc bash -c '${CONNEXION_KCADM} && k() { ${KCADM} "$1" "$2" ${CONFIG_KCADM} "\${@:3}"; }`
      + ` && ${parRoyaume}; code=$?; rm -f /tmp/kcadm.config; exit $code'`,
  };
}

/** Étapes du déploiement, dans l'ordre ; `modifie` marque celles après lesquelles un échec impose le retour arrière. */
export function etapesDeploiement(palier, manifeste, contenus, acces) {
  const { repertoire } = palier;
  const fichiers = FICHIERS.map((chemin) => ({
    nom: `composition : ${chemin}`,
    commande: deposer(repertoire, chemin),
    entree: contenus[chemin],
    modifie: true,
  }));
  return [
    { nom: "palier préparé", commande: `test -f ${repertoire}/.env || { echo "Palier non préparé : lancer preparer-le-palier.sh" >&2; exit 3; }` },
    etapeSecretsDemonstration(palier),
    etapeSauvegarde(palier, manifeste.version),
    ...fichiers,
    { nom: `images ${manifeste.version}`, commande: `cat > ${repertoire}/.env.images`, entree: variablesImages(manifeste), modifie: true },
    etapeTirage(palier, acces),
    { nom: "bascule et santé", commande: basculer(palier) },
    etapeComptesDemonstration(palier),
    etapeSecondFacteur(palier),
    etapeAmorcage(palier),
    etapeFumee(palier),
    {
      nom: "version validée",
      commande: `cd ${repertoire} && rm -rf valide.tmp && mkdir valide.tmp && cp -R ${COMPOSITION.join(" ")} valide.tmp/`
        + ` && rm -rf valide && mv valide.tmp valide`,
    },
  ];
}

/** Retour à la dernière version validée (composition et images) ; au premier déploiement il n'y en a pas. */
export function etapeRetourArriere(palier) {
  return {
    nom: "retour à la version validée",
    commande: `cd ${palier.repertoire} && if [ -d valide ]; then cp -R valide/. . && ${basculer(palier)};`
      + ` else echo "Premier déploiement : aucune version validée à rétablir" >&2; exit 4; fi`,
  };
}

/** Échec du déploiement, avec le journal des étapes et l'issue du retour arrière. */
export class DeploiementEchoue extends Error {
  constructor(message, journal) {
    super(message);
    this.name = "DeploiementEchoue";
    this.journal = journal;
  }
}

/**
 * Exécute les étapes avec l'exécuteur fourni (`({ commande, entree }) => Promise<{ code, sortie }>`). Rend le journal ; lève
 * `DeploiementEchoue` à la première étape en échec, après le retour arrière si le palier avait été modifié, et dit son issue.
 */
export async function deployer(executer, palier, manifeste, { contenus, acces }) {
  const journal = [];
  let modifie = false;
  for (const etape of etapesDeploiement(palier, manifeste, contenus, acces)) {
    const { code, sortie } = await executer(etape);
    journal.push({ etape: etape.nom, code, sortie });
    modifie ||= etape.modifie === true;
    if (code !== 0) {
      const issue = modifie ? ` ; ${await retourArriere(executer, palier, journal)}` : "";
      throw new DeploiementEchoue(`Étape « ${etape.nom} » en échec (code ${code})${issue}`, journal);
    }
  }
  return journal;
}

async function retourArriere(executer, palier, journal) {
  const etape = etapeRetourArriere(palier);
  const { code, sortie } = await executer(etape);
  journal.push({ etape: etape.nom, code, sortie });
  return code === 0 ? "version validée rétablie" : `retour arrière en échec (code ${code}) : palier à rétablir à la main`;
}
