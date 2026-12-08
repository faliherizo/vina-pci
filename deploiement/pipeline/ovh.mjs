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
    etapeSauvegarde(palier, manifeste.version),
    ...fichiers,
    { nom: `images ${manifeste.version}`, commande: `cat > ${repertoire}/.env.images`, entree: variablesImages(manifeste), modifie: true },
    etapeTirage(palier, acces),
    { nom: "bascule et santé", commande: basculer(palier) },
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
