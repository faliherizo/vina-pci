import { after, before, describe, it } from "node:test";
import assert from "node:assert/strict";
import { chmod, mkdir, mkdtemp, readFile, readdir, rm, writeFile } from "node:fs/promises";
import { tmpdir } from "node:os";
import { join } from "node:path";
import {
  COMPTES_DEMONSTRATION, DeploiementEchoue, FICHIERS, deployer, etapeAmorcage, etapeComptesDemonstration, etapeSecondFacteur, etapeSecretsDemonstration, etapeFumee, etapeRetourArriere, etapeSauvegarde, etapeTirage, etapesDeploiement, palierOvh,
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
      "secrets de démonstration complétés",
      "sauvegarde des bases",
      "composition : docker-compose.yml",
      "composition : initdb/01-roles.sh",
      "composition : keycloak/pci-plateforme-realm.json",
      "composition : keycloak/pci-demo-realm.json",
      "composition : amorcage/demonstration.sql",
      "images develop-0123456",
      "tirage des images",
      "bascule et santé",
      "comptes de démonstration",
      "second facteur des royaumes",
      "amorçage de la démonstration",
      "essai de fumée",
      "version validée",
    ]);
  });

  it("transmet la composition et les images par l'entrée standard", () => {
    // Act
    const etapes = etapesDeploiement(PALIER, MANIFESTE, CONTENUS);

    // Assert
    const etape = (nom) => etapes.find((candidate) => candidate.nom === nom);
    assert.equal(etape("composition : docker-compose.yml").entree, "contenu de docker-compose.yml");
    assert.match(etape("images develop-0123456").entree, /^PCI_IMAGE_API=ghcr\.io\/faliherizo\/pci-api@sha256:a{64}$/mu);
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

describe("comptes des royaumes", () => {
  const UUID_CANONIQUE = /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/u;
  const lireRoyaume = async (nom) => JSON.parse(await readFile(new URL(`../ovh/keycloak/${nom}-realm.json`, import.meta.url), "utf8"));

  it("donne à chaque compte un identifiant UUID canonique, celui que l'amorçage rattache par « sub »", async () => {
    // Arrange
    const royaumes = await Promise.all(["pci-plateforme", "pci-demo"].map(lireRoyaume));

    // Act
    const invalides = royaumes.flatMap((royaume) => royaume.users).filter((compte) => !UUID_CANONIQUE.test(compte.id));

    // Assert
    assert.deepEqual(invalides.map((compte) => compte.username), []);
  });

  it("ne rattache dans l'amorçage que des sujets qui existent dans le royaume de démonstration", async () => {
    // Arrange
    const amorcage = await readFile(new URL("../ovh/amorcage/demonstration.sql", import.meta.url), "utf8");
    const identifiants = new Set((await lireRoyaume("pci-demo")).users.map((compte) => compte.id));

    // Act
    const absents = [...amorcage.matchAll(/'(5c1f0e10-[0-9a-f-]+)'/gu)].map(([, sub]) => sub).filter((sub) => !identifiants.has(sub));

    // Assert
    assert.deepEqual(absents, []);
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
    assert.deepEqual(journal.map((ligne) => ligne.code), Array(16).fill(0));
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
    assert.deepEqual(appels.map((etape) => etape.nom), ["palier préparé", "secrets de démonstration complétés", "sauvegarde des bases"]);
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

describe("comptes de démonstration (ST-67) : une seule liste", () => {
  const racineDepot = new URL("../ovh/", import.meta.url);
  const lire = (chemin) => readFile(new URL(chemin, racineDepot), "utf8");
  const attendues = COMPTES_DEMONSTRATION.map((compte) => `PCI_DEMO_MDP_${compte}`).sort();
  const variables = (texte, motif) => [...new Set([...texte.matchAll(motif)].map((trouve) => trouve[1]))].sort();

  it("les royaumes n'emploient que les mots de passe de la liste, et tous", async () => {
    // Act
    const gabarits = variables((await lire("keycloak/pci-plateforme-realm.json")) + (await lire("keycloak/pci-demo-realm.json")),
      /\$\{(PCI_DEMO_MDP_[A-Z]+)\}/gu);

    // Assert
    assert.deepEqual(gabarits, attendues);
  });

  it("la préparation d'un palier neuf tire chaque mot de passe de la liste", async () => {
    // Act
    const tirees = variables(await lire("preparer-le-palier.sh"), /^(PCI_DEMO_MDP_[A-Z]+)=\$\(mdp\)$/gmu);

    // Assert
    assert.deepEqual(tirees, attendues);
  });

  it("la composition transmet chaque mot de passe de la liste à Keycloak", async () => {
    // Act
    const transmises = variables(await lire("docker-compose.yml"), /^ {6}(PCI_DEMO_MDP_[A-Z]+): \$\{\1:\?/gmu);

    // Assert
    assert.deepEqual(transmises, attendues);
  });
});

describe("etapeSecretsDemonstration (exécutée)", () => {
  const sh = creerExecuteur("sh", (commande) => ["-c", commande]);
  let racine;

  before(async () => {
    racine = await mkdtemp(join(tmpdir(), "pci-secrets-"));
  });

  after(async () => {
    await rm(racine, { recursive: true, force: true });
  });

  async function palierAvec(nom, env) {
    const repertoire = join(racine, nom);
    await mkdir(repertoire);
    await writeFile(join(repertoire, ".env"), env);
    return palierOvh({ repertoire, projet: "pci-dev" });
  }

  it("ajoute les seuls mots de passe manquants, sans toucher aux lignes existantes ni afficher de valeur", async () => {
    // Arrange
    const palier = await palierAvec("manquants", "PCI_DOMAINE=pci.exemple.ca\nPCI_DEMO_MDP_OPERATEUR=0123456789abcdef0123\n");

    // Act
    const { code, sortie } = await sh(etapeSecretsDemonstration(palier));

    // Assert
    assert.equal(code, 0);
    const env = await readFile(join(palier.repertoire, ".env"), "utf8");
    assert.match(env, /^PCI_DOMAINE=pci\.exemple\.ca\nPCI_DEMO_MDP_OPERATEUR=0123456789abcdef0123\n/u);
    assert.equal(env.match(/^PCI_DEMO_MDP_[A-Z]+=[0-9a-f]{20}$/gmu).length, COMPTES_DEMONSTRATION.length);
    assert.match(sortie, /Secret ajouté : PCI_DEMO_MDP_TI/u);
    assert.doesNotMatch(sortie, /[0-9a-f]{20}/u);
  });

  it("un .env sans fin de ligne garde sa dernière variable intacte", async () => {
    // Arrange
    const palier = await palierAvec("sans-fin-de-ligne", "PCI_DOMAINE=pci.exemple.ca");

    // Act
    const { code } = await sh(etapeSecretsDemonstration(palier));

    // Assert
    assert.equal(code, 0);
    assert.match(await readFile(join(palier.repertoire, ".env"), "utf8"), /^PCI_DOMAINE=pci\.exemple\.ca\nPCI_DEMO_MDP_OPERATEUR=[0-9a-f]{20}\n/u);
  });

  it("rejouée sur un palier complet, ne change rien", async () => {
    // Arrange
    const palier = await palierAvec("complet", "PCI_DOMAINE=pci.exemple.ca\n");
    await sh(etapeSecretsDemonstration(palier));
    const avant = await readFile(join(palier.repertoire, ".env"), "utf8");

    // Act
    const { code, sortie } = await sh(etapeSecretsDemonstration(palier));

    // Assert
    assert.equal(code, 0);
    assert.equal(sortie.trim(), "");
    assert.equal(await readFile(join(palier.repertoire, ".env"), "utf8"), avant);
  });
});

describe("etapeComptesDemonstration (exécutée)", () => {
  const sh = creerExecuteur("sh", (commande) => ["-c", commande]);
  const MDP_TI = "fedcba9876543210fedc";
  const ROYAUME = '{"redirectUris":["https://${PCI_DOMAINE}/*"],"users":[{"credentials":[{"value":"${PCI_DEMO_MDP_TI}"}]}]}';
  let racine;
  let cheminInitial;

  before(async () => {
    racine = await mkdtemp(join(tmpdir(), "pci-comptes-"));
    await mkdir(join(racine, "outils"));
    // Le faux docker consigne ses arguments ; ce qui part vers kcadm par l'entrée standard est gardé à part.
    await writeFile(join(racine, "outils", "docker"), [
      "#!/bin/sh",
      'printf "%s\\n" "$*" >> "$TRACE"',
      'case "$*" in *partialImport*) cat >> "$ENTREES"; echo \'{ "added" : 0, "skipped" : 1 }\' ;; esac',
      "exit 0",
    ].join("\n"));
    await chmod(join(racine, "outils", "docker"), 0o755);
    cheminInitial = process.env.PATH;
    process.env.PATH = `${join(racine, "outils")}:${cheminInitial}`;
  });

  after(async () => {
    process.env.PATH = cheminInitial;
    delete process.env.TRACE;
    delete process.env.ENTREES;
    await rm(racine, { recursive: true, force: true });
  });

  async function palierAvec(nom, env) {
    const repertoire = join(racine, nom);
    await mkdir(join(repertoire, "keycloak"), { recursive: true });
    await writeFile(join(repertoire, ".env"), env);
    await writeFile(join(repertoire, "keycloak", "pci-plateforme-realm.json"), ROYAUME);
    await writeFile(join(repertoire, "keycloak", "pci-demo-realm.json"), ROYAUME);
    process.env.TRACE = join(repertoire, "trace");
    process.env.ENTREES = join(repertoire, "entrees");
    await writeFile(process.env.TRACE, "");
    await writeFile(process.env.ENTREES, "");
    return palierOvh({ repertoire, projet: "pci-dev" });
  }

  it("importe chaque royaume substitué en partie, sans écraser, puis rend ses rôles à l'opérateur", async () => {
    // Arrange
    const palier = await palierAvec("nominal", `PCI_DOMAINE=pci.exemple.ca\nPCI_DEMO_MDP_TI=${MDP_TI}\n`);

    // Act
    const { code } = await sh(etapeComptesDemonstration(palier));

    // Assert
    assert.equal(code, 0);
    const trace = await readFile(process.env.TRACE, "utf8");
    assert.match(trace, /create partialImport --config \/tmp\/kcadm\.config -r pci-plateforme -s ifResourceExists=SKIP/u);
    assert.match(trace, /create partialImport --config \/tmp\/kcadm\.config -r pci-demo -s ifResourceExists=SKIP/u);
    assert.match(trace, /add-roles --config \/tmp\/kcadm\.config -r pci-plateforme --uusername operateur-plateforme --rolename plateforme\.soutien\.lire --rolename plateforme\.soutien\.traiter/u);
    const envoye = await readFile(process.env.ENTREES, "utf8");
    assert.equal(envoye, ROYAUME.replace("${PCI_DOMAINE}", "pci.exemple.ca").replace("${PCI_DEMO_MDP_TI}", MDP_TI).repeat(2));
  });

  it("n'écrit aucun mot de passe dans le journal du déploiement ni dans la commande", async () => {
    // Arrange
    const palier = await palierAvec("discret", `PCI_DOMAINE=pci.exemple.ca\nPCI_DEMO_MDP_TI=${MDP_TI}\n`);
    const etape = etapeComptesDemonstration(palier);

    // Act
    const { sortie } = await sh(etape);

    // Assert
    assert.doesNotMatch(sortie, new RegExp(MDP_TI, "u"));
    assert.doesNotMatch(etape.commande, new RegExp(MDP_TI, "u"));
    assert.doesNotMatch(await readFile(process.env.TRACE, "utf8"), new RegExp(MDP_TI, "u"));
  });

  it("un mot de passe absent du .env arrête l'étape avant tout envoi à Keycloak", async () => {
    // Arrange
    const palier = await palierAvec("absent", "PCI_DOMAINE=pci.exemple.ca\n");

    // Act
    const { code, sortie } = await sh(etapeComptesDemonstration(palier));

    // Assert
    assert.notEqual(code, 0);
    assert.match(sortie, /Gabarit non substitué dans pci-plateforme/u);
    assert.equal(await readFile(process.env.TRACE, "utf8"), "");
  });

  it("une valeur de forme non sûre n'est jamais substituée", async () => {
    // Arrange
    const palier = await palierAvec("non-sure", "PCI_DOMAINE=pci.exemple.ca\nPCI_DEMO_MDP_TI=a|b&c\n");

    // Act
    const { code } = await sh(etapeComptesDemonstration(palier));

    // Assert
    assert.notEqual(code, 0);
    assert.equal(await readFile(process.env.ENTREES, "utf8"), "");
  });
});

describe("etapeSecondFacteur (exécutée)", () => {
  const sh = creerExecuteur("sh", (commande) => ["-c", commande]);
  let racine;
  let cheminInitial;

  before(async () => {
    racine = await mkdtemp(join(tmpdir(), "pci-otp-"));
    await mkdir(join(racine, "outils"));
    // Le faux docker exécute le script destiné au conteneur avec un faux kcadm. Ce dernier consigne ses arguments et imite Keycloak
    // 26.8 : par royaume, l'exécution OTP (fichier « otp-<royaume> » : priorité,fournisseur,id,exigence) est créée DISABLED, un PUT
    // sans priorité la remet à 0, et la lecture rend les exécutions triées par priorité. PANNE=get fait échouer toute lecture.
    await writeFile(join(racine, "outils", "docker"), [
      "#!/bin/bash",
      'script="${@: -1}"',
      'exec bash -c "${script//\\/opt\\/keycloak\\/bin\\/kcadm.sh/$KCADM_FACTICE}"',
    ].join("\n"));
    await writeFile(join(racine, "outils", "kcadm"), [
      "#!/bin/bash",
      'printf "%s\\n" "$*" >> "$TRACE"',
      'royaume=$(printf "%s\\n" "$@" | sed -n "/^-r$/{n;p;}")',
      'champs=$(printf "%s\\n" "$@" | sed -n "/^--fields$/{n;p;}")',
      'corps=$(printf "%s\\n" "$@" | sed -n "/^-b$/{n;p;}")',
      'case "$1 $2" in',
      '  "get authentication/flows/"*)',
      '    [ "$PANNE" = get ] && exit 1',
      '    { echo "10,pci-formulaire-connexion-anti-robot,e-1,REQUIRED"; [ -f "$ETAT/otp-$royaume" ] && cat "$ETAT/otp-$royaume"; } \\',
      '      | sort -t, -k1,1n | while IFS=, read -r priorite fournisseur id exigence; do',
      '        case "$champs" in providerId) echo "$fournisseur" ;; id,providerId) echo "$id,$fournisseur" ;;',
      '          providerId,requirement) echo "$fournisseur,$exigence" ;; esac',
      '      done ;;',
      '  "create authentication/flows/"*) echo "20,auth-otp-form,e-otp,DISABLED" > "$ETAT/otp-$royaume" ;;',
      '  "update authentication/flows/"*)',
      '    exigence=$(echo "$corps" | sed -nE "s/.*\\"requirement\\":\\"([A-Z]+)\\".*/\\1/p")',
      '    priorite=$(echo "$corps" | sed -nE "s/.*\\"priority\\":([0-9]+).*/\\1/p")',
      '    echo "${priorite:-0},auth-otp-form,e-otp,$exigence" > "$ETAT/otp-$royaume" ;;',
      "esac",
      "exit 0",
    ].join("\n"));
    await chmod(join(racine, "outils", "docker"), 0o755);
    await chmod(join(racine, "outils", "kcadm"), 0o755);
    cheminInitial = process.env.PATH;
    process.env.PATH = `${join(racine, "outils")}:${cheminInitial}`;
    process.env.KCADM_FACTICE = join(racine, "outils", "kcadm");
  });

  after(async () => {
    process.env.PATH = cheminInitial;
    for (const variable of ["TRACE", "ETAT", "KCADM_FACTICE", "PANNE"]) delete process.env[variable];
    await rm(racine, { recursive: true, force: true });
  });

  async function palierNeuf(nom) {
    const repertoire = join(racine, nom);
    await mkdir(join(repertoire, "etat"), { recursive: true });
    process.env.TRACE = join(repertoire, "trace");
    process.env.ETAT = join(repertoire, "etat");
    delete process.env.PANNE;
    await writeFile(process.env.TRACE, "");
    return palierOvh({ repertoire, projet: "pci-dev" });
  }

  it("pose la politique OTP, ajoute l'exécution manquante et la rend obligatoire après le formulaire anti-robot", async () => {
    // Arrange
    const palier = await palierNeuf("neuf");

    // Act
    const { code } = await sh(etapeSecondFacteur(palier));

    // Assert
    assert.equal(code, 0);
    const trace = await readFile(process.env.TRACE, "utf8");
    for (const royaume of ["pci-plateforme", "pci-demo"]) {
      assert.match(trace, new RegExp(`update realms/${royaume} --config /tmp/kcadm\\.config -s otpPolicyType=totp -s otpPolicyAlgorithm=HmacSHA1 `
        + "-s otpPolicyDigits=6 -s otpPolicyPeriod=30 -s otpPolicyLookAheadWindow=1 -s otpPolicyCodeReusable=false", "u"));
      assert.match(trace, new RegExp(`create authentication/flows/pci-navigateur%20formulaires/executions/execution --config \\S+ -r ${royaume} `
        + "-s provider=auth-otp-form", "u"));
      assert.match(trace, new RegExp(`-r ${royaume} -b \\{"id":"e-otp","requirement":"REQUIRED","priority":20\\}`, "u"));
      assert.equal(await readFile(join(process.env.ETAT, `otp-${royaume}`), "utf8"), "20,auth-otp-form,e-otp,REQUIRED\n");
    }
  });

  it("rejouée, ne crée aucune exécution de plus", async () => {
    // Arrange
    const palier = await palierNeuf("rejouee");
    await sh(etapeSecondFacteur(palier));
    await writeFile(process.env.TRACE, "");

    // Act
    const { code } = await sh(etapeSecondFacteur(palier));

    // Assert
    assert.equal(code, 0);
    assert.doesNotMatch(await readFile(process.env.TRACE, "utf8"), /create /u);
  });

  it("remet en ordre une exécution laissée désactivée ou placée avant le formulaire anti-robot", async () => {
    // Arrange
    const palier = await palierNeuf("partielle");
    await writeFile(join(process.env.ETAT, "otp-pci-demo"), "0,auth-otp-form,e-otp,DISABLED\n");

    // Act
    const { code } = await sh(etapeSecondFacteur(palier));

    // Assert
    assert.equal(code, 0);
    assert.equal(await readFile(join(process.env.ETAT, "otp-pci-demo"), "utf8"), "20,auth-otp-form,e-otp,REQUIRED\n");
  });

  it("échoue sans rien créer quand la lecture des exécutions échoue", async () => {
    // Arrange
    const palier = await palierNeuf("panne");
    process.env.PANNE = "get";

    // Act
    const { code } = await sh(etapeSecondFacteur(palier));

    // Assert
    assert.notEqual(code, 0);
    assert.doesNotMatch(await readFile(process.env.TRACE, "utf8"), /create /u);
  });
});

