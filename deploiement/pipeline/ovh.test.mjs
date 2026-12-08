import { after, before, describe, it } from "node:test";
import assert from "node:assert/strict";
import { chmod, mkdir, mkdtemp, readdir, rm, writeFile } from "node:fs/promises";
import { tmpdir } from "node:os";
import { join } from "node:path";
import {
  DeploiementEchoue, FICHIERS, deployer, etapeAmorcage, etapeFumee, etapeRetourArriere, etapeSauvegarde, etapeTirage, etapesDeploiement, palierOvh,
} from "./ovh.mjs";
import { creerExecuteur } from "./executeur.mjs";
import { creerManifeste } from "./manifeste.mjs";
import { LivraisonRefusee } from "./paliers.mjs";

const PALIER = palierOvh({ repertoire: "~/pci-dev", projet: "pci-dev" });
const MANIFESTE = creerManifeste({ version: "develop-0123456", registre: "ghcr.io/faliherizo",
  empreintes: { api: `sha256:${"a".repeat(64)}`, web: `sha256:${"b".repeat(64)}`, oidc: `sha256:${"c".repeat(64)}` } });
const CONTENUS = Object.fromEntries(FICHIERS.map((chemin) => [chemin, `contenu de ${chemin}`]));
const ACCES = { serveur: "ghcr.io", utilisateur: "pci-livraison", jeton: "jeton-ephemere" };

/** Exécuteur enregistreur : rend le code prévu pour l'étape nommée, 0 sinon. */
function enregistreur(echecs = {}) {
  const appels = [];
  const executer = async (etape) => {
    appels.push(etape);
    const code = echecs[etape.nom] ?? 0;
    return { code, sortie: code === 0 ? "" : `échec ${etape.nom}` };
  };
  return { appels, executer };
}

describe("palierOvh", () => {
  for (const repertoire of ["~/pci dev", "~/pci;id", "~/../root", "$(id)", "~autre/pci", "-P", "/srv/pci\nid"]) {
    it(`refuse le répertoire « ${repertoire} »`, () => {
      // Act & Assert
      assert.throws(() => palierOvh({ repertoire, projet: "pci-dev" }), LivraisonRefusee);
    });
  }

  it("admet un répertoire du compte ou absolu", () => {
    // Act
    const palier = palierOvh({ repertoire: "/home/deploy/pci-dev", projet: "pci-dev" });

    // Assert
    assert.equal(palier.repertoire, "/home/deploy/pci-dev");
  });

  it("refuse un nom de projet Compose hors norme", () => {
    // Act & Assert
    assert.throws(() => palierOvh({ repertoire: "~/pci-dev", projet: "PCI dev" }), /Projet Compose invalide/u);
  });
});

describe("etapesDeploiement", () => {
  it("sauvegarde avant toute écriture et ne valide la version qu'après l'essai de fumée", () => {
    // Act
    const etapes = etapesDeploiement(PALIER, MANIFESTE, CONTENUS);

    // Assert
    assert.deepEqual(etapes.map((etape) => etape.nom), [
      "palier préparé",
      "sauvegarde des bases",
      "composition : docker-compose.yml",
      "composition : initdb/01-roles.sh",
      "composition : keycloak/pci-plateforme-realm.json",
      "composition : keycloak/pci-demo-realm.json",
      "composition : amorcage/demonstration.sql",
      "images develop-0123456",
      "tirage des images",
      "bascule et santé",
      "amorçage de la démonstration",
      "essai de fumée",
      "version validée",
    ]);
  });

  it("transmet la composition et les images par l'entrée standard", () => {
    // Act
    const etapes = etapesDeploiement(PALIER, MANIFESTE, CONTENUS);

    // Assert
    assert.equal(etapes[2].entree, "contenu de docker-compose.yml");
    assert.match(etapes[7].entree, /^PCI_IMAGE_API=ghcr\.io\/faliherizo\/pci-api@sha256:a{64}$/mu);
  });

  it("bascule sans construire, en attendant la santé des services", () => {
    // Act
    const bascule = etapesDeploiement(PALIER, MANIFESTE, CONTENUS).find((etape) => etape.nom === "bascule et santé");

    // Assert
    assert.equal(bascule.commande, "cd ~/pci-dev && docker compose --env-file .env --env-file .env.images -p pci-dev"
      + " up -d --no-build --remove-orphans --wait --wait-timeout 600");
  });

  it("enregistre comme validées la composition et les images en place", () => {
    // Act
    const validee = etapesDeploiement(PALIER, MANIFESTE, CONTENUS).at(-1);

    // Assert
    assert.equal(validee.commande, "cd ~/pci-dev && rm -rf valide.tmp && mkdir valide.tmp"
      + " && cp -R docker-compose.yml initdb keycloak amorcage .env.images valide.tmp/ && rm -rf valide && mv valide.tmp valide");
  });
});

describe("etapeAmorcage", () => {
  it("passe le domaine du .env à psql comme variable, jamais dans le texte de la commande SQL", () => {
    // Act
    const { commande } = etapeAmorcage(PALIER);

    // Assert
    assert.match(commande, /^domaine=\$\(sed -n 's\/\^PCI_DOMAINE=\/\/p' ~\/pci-dev\/\.env\) && test -n "\$domaine" && /u);
    assert.match(commande, / exec -T -e PCI_DOMAINE_AMORCAGE="\$domaine" postgres sh -c 'psql -q -X -v ON_ERROR_STOP=1 /u);
    assert.match(commande, /-v domaine="\$PCI_DOMAINE_AMORCAGE"' < amorcage\/demonstration\.sql$/u);
  });
});

describe("fichiers de la composition", () => {
  it("rend lisibles par les conteneurs les fichiers montés, sans toucher au répertoire du palier", () => {
    // Act
    const commandes = etapesDeploiement(PALIER, MANIFESTE, CONTENUS).filter((etape) => etape.nom.startsWith("composition : "))
      .map((etape) => etape.commande);

    // Assert
    assert.deepEqual(commandes, [
      "cat > ~/pci-dev/docker-compose.yml",
      "mkdir -p ~/pci-dev/initdb && chmod 755 ~/pci-dev/initdb && cat > ~/pci-dev/initdb/01-roles.sh && chmod 644 ~/pci-dev/initdb/01-roles.sh",
      "mkdir -p ~/pci-dev/keycloak && chmod 755 ~/pci-dev/keycloak && cat > ~/pci-dev/keycloak/pci-plateforme-realm.json"
        + " && chmod 644 ~/pci-dev/keycloak/pci-plateforme-realm.json",
      "mkdir -p ~/pci-dev/keycloak && chmod 755 ~/pci-dev/keycloak && cat > ~/pci-dev/keycloak/pci-demo-realm.json"
        + " && chmod 644 ~/pci-dev/keycloak/pci-demo-realm.json",
      "mkdir -p ~/pci-dev/amorcage && chmod 755 ~/pci-dev/amorcage && cat > ~/pci-dev/amorcage/demonstration.sql"
        + " && chmod 644 ~/pci-dev/amorcage/demonstration.sql",
    ]);
  });
});

describe("etapeFumee", () => {
  it("exige que la route de session de démonstration n'existe pas (401 ou 404)", () => {
    // Act
    const { commande } = etapeFumee(PALIER);

    // Assert
    assert.match(commande, /wget -q -S -O \/dev\/null http:\/\/127\.0\.0\.1:8080\/api\/v1\/developpement\/profils 2>&1 \| grep -qE "HTTP\/\[0-9\.\]\+ \(401\|404\)"'$/u);
  });
});

/** Exécution réelle de l'étape de sauvegarde dans `sh`, avec un faux `docker` qui imite `exec … pg_dumpall`. */
describe("etapeSauvegarde (exécutée)", () => {
  const sh = creerExecuteur("sh", (commande) => ["-c", commande]);
  let racine;
  let cheminInitial;

  before(async () => {
    racine = await mkdtemp(join(tmpdir(), "pci-sauvegarde-"));
    await mkdir(join(racine, "outils"));
    // Le faux docker rend le vidage voulu par FAUX_VIDAGE : « ok » (contenu), « vide » (rien), « echec » (code 1).
    await writeFile(join(racine, "outils", "docker"), [
      "#!/bin/sh",
      'case "$*" in',
      '  *pg_dumpall*) case "$FAUX_VIDAGE" in ok) echo "CREATE TABLE t();" ;; vide) ;; *) exit 1 ;; esac ;;',
      "  *) exit 0 ;;",
      "esac",
    ].join("\n"));
    await chmod(join(racine, "outils", "docker"), 0o755);
    cheminInitial = process.env.PATH;
    process.env.PATH = `${join(racine, "outils")}:${cheminInitial}`;
  });

  after(async () => {
    process.env.PATH = cheminInitial;
    await rm(racine, { recursive: true, force: true });
  });

  async function palierExistant(nom) {
    const repertoire = join(racine, nom);
    await mkdir(join(repertoire, "valide"), { recursive: true });
    return palierOvh({ repertoire, projet: "pci-dev" });
  }

  it("premier déploiement (aucune version validée) : rien à sauvegarder, l'étape réussit", async () => {
    // Arrange
    const repertoire = join(racine, "neuf");
    await mkdir(repertoire);
    process.env.FAUX_VIDAGE = "echec";

    // Act
    const { code, sortie } = await sh(etapeSauvegarde(palierOvh({ repertoire, projet: "pci-dev" }), "1.0.0"));

    // Assert
    assert.equal(code, 0);
    assert.match(sortie, /Premier déploiement/u);
  });

  it("palier existant : le vidage est compressé dans sauvegardes/", async () => {
    // Arrange
    const palier = await palierExistant("ok");
    process.env.FAUX_VIDAGE = "ok";

    // Act
    const { code } = await sh(etapeSauvegarde(palier, "1.0.0"));

    // Assert
    assert.equal(code, 0);
    assert.match((await readdir(join(palier.repertoire, "sauvegardes"))).join(), /^pci-1\.0\.0-\d{8}-\d{6}\.sql\.gz$/u);
  });

  it("un pg_dumpall en échec fait échouer l'étape", async () => {
    // Arrange
    const palier = await palierExistant("echec");
    process.env.FAUX_VIDAGE = "echec";

    // Act
    const { code } = await sh(etapeSauvegarde(palier, "1.0.0"));

    // Assert
    assert.notEqual(code, 0);
  });

  it("un vidage vide fait échouer l'étape", async () => {
    // Arrange
    const palier = await palierExistant("vide");
    process.env.FAUX_VIDAGE = "vide";

    // Act
    const { code } = await sh(etapeSauvegarde(palier, "1.0.0"));

    // Assert
    assert.notEqual(code, 0);
  });
});

describe("deployer", () => {
  it("exécute toutes les étapes dans l'ordre et rend leur journal", async () => {
    // Arrange
    const { executer } = enregistreur();

    // Act
    const journal = await deployer(executer, PALIER, MANIFESTE, { contenus: CONTENUS });

    // Assert
    assert.deepEqual(journal.map((ligne) => ligne.code), Array(13).fill(0));
  });

  it("un palier non préparé arrête tout, sans retour arrière", async () => {
    // Arrange
    const { appels, executer } = enregistreur({ "palier préparé": 3 });

    // Act
    const echec = await deployer(executer, PALIER, MANIFESTE, { contenus: CONTENUS }).catch((erreur) => erreur);

    // Assert
    assert.equal(echec.message, "Étape « palier préparé » en échec (code 3)");
    assert.equal(appels.length, 1);
  });

  it("une sauvegarde en échec arrête tout avant la moindre écriture, sans retour arrière", async () => {
    // Arrange
    const { appels, executer } = enregistreur({ "sauvegarde des bases": 1 });

    // Act
    await deployer(executer, PALIER, MANIFESTE, { contenus: CONTENUS }).catch(() => {});

    // Assert
    assert.deepEqual(appels.map((etape) => etape.nom), ["palier préparé", "sauvegarde des bases"]);
  });

  it("une bascule en échec rétablit la version validée et le dit", async () => {
    // Arrange
    const { appels, executer } = enregistreur({ "bascule et santé": 1 });

    // Act
    const echec = await deployer(executer, PALIER, MANIFESTE, { contenus: CONTENUS }).catch((erreur) => erreur);

    // Assert
    assert.ok(echec instanceof DeploiementEchoue);
    assert.equal(echec.message, "Étape « bascule et santé » en échec (code 1) ; version validée rétablie");
    assert.equal(appels.at(-1).nom, "retour à la version validée");
  });

  it("une écriture de composition en échec rétablit aussi la version validée", async () => {
    // Arrange
    const { appels, executer } = enregistreur({ "composition : docker-compose.yml": 1 });

    // Act
    await deployer(executer, PALIER, MANIFESTE, { contenus: CONTENUS }).catch(() => {});

    // Assert
    assert.equal(appels.at(-1).nom, "retour à la version validée");
  });

  it("un essai de fumée en échec ne valide pas la version", async () => {
    // Arrange
    const { appels, executer } = enregistreur({ "essai de fumée": 1 });

    // Act
    await deployer(executer, PALIER, MANIFESTE, { contenus: CONTENUS }).catch(() => {});

    // Assert
    assert.equal(appels.some((etape) => etape.nom === "version validée"), false);
  });

  it("un retour arrière impossible est annoncé comme tel", async () => {
    // Arrange
    const { executer } = enregistreur({ "tirage des images": 18, "retour à la version validée": 4 });

    // Act
    const echec = await deployer(executer, PALIER, MANIFESTE, { contenus: CONTENUS }).catch((erreur) => erreur);

    // Assert
    assert.equal(echec.message,
      "Étape « tirage des images » en échec (code 18) ; retour arrière en échec (code 4) : palier à rétablir à la main");
  });

  it("transmet l'accès au registre à l'étape de tirage", async () => {
    // Arrange
    const { appels, executer } = enregistreur();

    // Act
    await deployer(executer, PALIER, MANIFESTE, { contenus: CONTENUS, acces: ACCES });

    // Assert
    assert.equal(appels.find((etape) => etape.nom === "tirage des images").entree, "jeton-ephemere");
  });
});

describe("etapeRetourArriere", () => {
  it("rétablit composition et images validées, ou signale qu'il n'y en a pas", () => {
    // Act
    const { commande } = etapeRetourArriere(PALIER);

    // Assert
    assert.match(commande, /^cd ~\/pci-dev && if \[ -d valide \]; then cp -R valide\/\. \. && /u);
    assert.match(commande, /else echo "Premier déploiement : aucune version validée à rétablir" >&2; exit 4; fi$/u);
  });
});

describe("etapeTirage", () => {
  it("sans accès, tire les images avec la configuration Docker du serveur", () => {
    // Act
    const etape = etapeTirage(PALIER, undefined);

    // Assert
    assert.equal(etape.commande, "cd ~/pci-dev && docker compose --env-file .env --env-file .env.images -p pci-dev pull --quiet");
  });

  it("avec accès, se connecte dans une configuration temporaire effacée, sans le jeton dans la commande", () => {
    // Act
    const etape = etapeTirage(PALIER, ACCES);

    // Assert
    assert.match(etape.commande, /^configuration=\$\(mktemp -d\) && trap 'rm -rf "\$configuration"' EXIT && export DOCKER_CONFIG=/u);
    assert.match(etape.commande, /docker login ghcr\.io -u pci-livraison --password-stdin/u);
    assert.doesNotMatch(etape.commande, /jeton-ephemere/u);
    assert.equal(etape.entree, "jeton-ephemere");
  });

  it("refuse un registre hors norme", () => {
    // Act & Assert
    assert.throws(() => etapeTirage(PALIER, { ...ACCES, serveur: "ghcr.io;id" }), /Registre invalide/u);
  });

  it("refuse un utilisateur du registre hors norme", () => {
    // Act & Assert
    assert.throws(() => etapeTirage(PALIER, { ...ACCES, utilisateur: "a b" }), /Utilisateur du registre invalide/u);
  });
});
