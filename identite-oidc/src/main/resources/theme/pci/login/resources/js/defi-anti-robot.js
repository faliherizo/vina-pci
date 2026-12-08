/*
 * ST-55 (ADR 0055) — défi anti-robot du formulaire de connexion (B.10.19), principe d'ALTCHA, sans service tiers.
 *
 * Le serveur publie, dans le champ caché #pci-defi-reponse : un sel, l'empreinte SHA-256 attendue et une borne. Le navigateur
 * cherche, en arrière-plan, le nombre n de [0, borne] tel que SHA-256(sel + n) vaille l'empreinte, puis le dépose dans le champ.
 * Aucune action de la personne (WCAG 2.2, critère 3.3.8 Authentification accessible) ; la zone #pci-defi-etat (role="status")
 * annonce le début et la fin. Une soumission faite avant la fin attend la solution, puis part d'elle-même.
 *
 * Web Crypto (crypto.subtle) n'existe que dans un contexte sécurisé (HTTPS, localhost) : ailleurs, une implémentation SHA-256 en
 * JavaScript prend le relais (ex. pile de tests jointe par http://web:8080).
 */
(function (racine, fabrique) {
  "use strict";
  var api = fabrique();
  if (typeof module === "object" && module.exports) {
    module.exports = api;
  } else if (racine && racine.document) {
    api.demarrer(racine);
  }
})(typeof window !== "undefined" ? window : undefined, function () {
  "use strict";

  /** Nombre d'empreintes calculées entre deux pauses rendues au navigateur. */
  var TAILLE_LOT = 2000;

  var K = [
    0x428a2f98, 0x71374491, 0xb5c0fbcf, 0xe9b5dba5, 0x3956c25b, 0x59f111f1, 0x923f82a4, 0xab1c5ed5,
    0xd807aa98, 0x12835b01, 0x243185be, 0x550c7dc3, 0x72be5d74, 0x80deb1fe, 0x9bdc06a7, 0xc19bf174,
    0xe49b69c1, 0xefbe4786, 0x0fc19dc6, 0x240ca1cc, 0x2de92c6f, 0x4a7484aa, 0x5cb0a9dc, 0x76f988da,
    0x983e5152, 0xa831c66d, 0xb00327c8, 0xbf597fc7, 0xc6e00bf3, 0xd5a79147, 0x06ca6351, 0x14292967,
    0x27b70a85, 0x2e1b2138, 0x4d2c6dfc, 0x53380d13, 0x650a7354, 0x766a0abb, 0x81c2c92e, 0x92722c85,
    0xa2bfe8a1, 0xa81a664b, 0xc24b8b70, 0xc76c51a3, 0xd192e819, 0xd6990624, 0xf40e3585, 0x106aa070,
    0x19a4c116, 0x1e376c08, 0x2748774c, 0x34b0bcb5, 0x391c0cb3, 0x4ed8aa4a, 0x5b9cca4f, 0x682e6ff3,
    0x748f82ee, 0x78a5636f, 0x84c87814, 0x8cc70208, 0x90befffa, 0xa4506ceb, 0xbef9a3f7, 0xc67178f2
  ];

  function rotr(x, n) {
    return (x >>> n) | (x << (32 - n));
  }

  function hex(octets) {
    var texte = "";
    for (var i = 0; i < octets.length; i++) {
      texte += (octets[i] < 16 ? "0" : "") + octets[i].toString(16);
    }
    return texte;
  }

  function messageEnMots(octets) {
    var longueur = octets.length;
    var blocs = (longueur + 9 + 63) >> 6;
    var mots = new Uint32Array(blocs * 16);
    for (var i = 0; i < longueur; i++) {
      mots[i >> 2] |= octets[i] << (24 - (i % 4) * 8);
    }
    mots[longueur >> 2] |= 0x80 << (24 - (longueur % 4) * 8);
    mots[blocs * 16 - 1] = (longueur * 8) >>> 0;
    mots[blocs * 16 - 2] = Math.floor((longueur * 8) / 0x100000000);
    return mots;
  }

  function compresser(h, mots, debut, w) {
    for (var t = 0; t < 64; t++) {
      if (t < 16) {
        w[t] = mots[debut + t];
      } else {
        var s0 = rotr(w[t - 15], 7) ^ rotr(w[t - 15], 18) ^ (w[t - 15] >>> 3);
        var s1 = rotr(w[t - 2], 17) ^ rotr(w[t - 2], 19) ^ (w[t - 2] >>> 10);
        w[t] = (w[t - 16] + s0 + w[t - 7] + s1) | 0;
      }
    }
    var a = h[0], b = h[1], c = h[2], d = h[3], e = h[4], f = h[5], g = h[6], k = h[7];
    for (var j = 0; j < 64; j++) {
      var t1 = (k + (rotr(e, 6) ^ rotr(e, 11) ^ rotr(e, 25)) + ((e & f) ^ (~e & g)) + K[j] + w[j]) | 0;
      var t2 = ((rotr(a, 2) ^ rotr(a, 13) ^ rotr(a, 22)) + ((a & b) ^ (a & c) ^ (b & c))) | 0;
      k = g; g = f; f = e; e = (d + t1) | 0; d = c; c = b; b = a; a = (t1 + t2) | 0;
    }
    var valeurs = [a, b, c, d, e, f, g, k];
    for (var i = 0; i < 8; i++) {
      h[i] = (h[i] + valeurs[i]) | 0;
    }
  }

  /** SHA-256 d'un texte UTF-8, en hexadécimal minuscule (implémentation de repli, FIPS 180-4). */
  function sha256Hex(texte) {
    var mots = messageEnMots(new TextEncoder().encode(texte));
    var h = [0x6a09e667, 0xbb67ae85, 0x3c6ef372, 0xa54ff53a, 0x510e527f, 0x9b05688c, 0x1f83d9ab, 0x5be0cd19];
    var w = new Uint32Array(64);
    for (var debut = 0; debut < mots.length; debut += 16) {
      compresser(h, mots, debut, w);
    }
    var octets = new Uint8Array(32);
    for (var i = 0; i < 8; i++) {
      octets[i * 4] = h[i] >>> 24;
      octets[i * 4 + 1] = (h[i] >>> 16) & 0xff;
      octets[i * 4 + 2] = (h[i] >>> 8) & 0xff;
      octets[i * 4 + 3] = h[i] & 0xff;
    }
    return hex(octets);
  }

  /** Empreinte par Web Crypto (asynchrone). */
  function calculateurWebCrypto(subtle) {
    var encodeur = new TextEncoder();
    return function (texte) {
      return subtle.digest("SHA-256", encodeur.encode(texte)).then(function (tampon) {
        return hex(new Uint8Array(tampon));
      });
    };
  }

  /** Web Crypto quand le contexte le permet, implémentation JavaScript sinon. */
  function calculateurPour(fenetre) {
    var subtle = fenetre && fenetre.crypto && fenetre.crypto.subtle;
    return subtle ? calculateurWebCrypto(subtle) : sha256Hex;
  }

  function pause() {
    return new Promise(function (suite) {
      setTimeout(suite, 0);
    });
  }

  /**
   * Cherche le nombre de [0, borne] dont l'empreinte de (sel + nombre) vaut l'empreinte du défi.
   * @returns {Promise<number|null>} le nombre trouvé, ou null s'il n'existe pas dans la borne
   */
  async function resoudre(defi, calculer) {
    for (var debut = 0; debut <= defi.borne; debut += TAILLE_LOT) {
      var fin = Math.min(debut + TAILLE_LOT - 1, defi.borne);
      var candidats = [];
      for (var n = debut; n <= fin; n++) {
        candidats.push(calculer(defi.sel + n));
      }
      var empreintes = await Promise.all(candidats);
      var trouve = empreintes.indexOf(defi.empreinte);
      if (trouve >= 0) {
        return debut + trouve;
      }
      await pause();
    }
    return null;
  }

  function lireDefi(champ) {
    if (champ.dataset.algorithme !== "SHA-256") {
      return null;
    }
    var borne = Number.parseInt(champ.dataset.borne, 10);
    if (!champ.dataset.sel || !champ.dataset.empreinte || !Number.isInteger(borne) || borne < 1) {
      return null;
    }
    return { sel: champ.dataset.sel, empreinte: champ.dataset.empreinte, borne: borne };
  }

  function soumettre(formulaire) {
    if (typeof formulaire.requestSubmit === "function") {
      formulaire.requestSubmit();
    } else {
      formulaire.submit();
    }
  }

  /** Écrit un message dans la zone d'état (role="status"), si la page en a une. */
  function annonceur(etat) {
    return function (message) {
      if (etat) {
        etat.textContent = message;
      }
    };
  }

  /**
   * Résout le défi, dépose la réponse et annonce l'issue ; suivi.nombre vaut le nombre trouvé, ou null si c'est impossible.
   * @returns {Promise<number|null>}
   */
  function resoudreEtAnnoncer(champ, calculer, annoncer, suivi) {
    var defi = lireDefi(champ);
    annoncer(champ.dataset.messageEnCours);
    return (defi ? resoudre(defi, calculer) : Promise.resolve(null))
      .catch(function () {
        return null;
      })
      .then(function (nombre) {
        suivi.termine = true;
        suivi.nombre = nombre;
        if (nombre !== null) {
          champ.value = String(nombre);
        }
        annoncer(nombre === null ? champ.dataset.messageImpossible : champ.dataset.messageTermine);
        return nombre;
      });
  }

  /**
   * Retient toute soumission tant que la réponse n'est pas déposée : elle repart d'elle-même une fois la solution trouvée. Si la
   * résolution est impossible, elle n'est jamais envoyée sans réponse (le serveur répondrait « activez JavaScript », ce qui serait
   * faux) et le message exact est annoncé de nouveau (WCAG 3.3.3).
   * Capture : passe avant le gestionnaire « onsubmit » du gabarit, qui désactive le bouton de connexion.
   */
  function retenirLaSoumission(champ, resolution, annoncer, suivi) {
    var formulaire = champ.form;
    formulaire.addEventListener("submit", function (evenement) {
      if (suivi.termine && suivi.nombre !== null) {
        return;
      }
      evenement.preventDefault();
      evenement.stopImmediatePropagation();
      if (suivi.termine) {
        annoncer(champ.dataset.messageImpossible);
        return;
      }
      resolution.then(function (nombre) {
        if (nombre !== null) {
          soumettre(formulaire);
        }
      });
    }, true);
  }

  /**
   * Branche le défi sur le formulaire de la page : résolution immédiate, annonce de l'état, soumission retenue jusqu'à la fin.
   * @returns {Promise<number|null>|null} la résolution en cours, ou null si la page ne porte aucun défi
   */
  function brancher(document, calculer) {
    var champ = document.getElementById("pci-defi-reponse");
    if (!champ) {
      return null;
    }
    var annoncer = annonceur(document.getElementById("pci-defi-etat"));
    var suivi = { termine: false, nombre: null };
    var resolution = resoudreEtAnnoncer(champ, calculer, annoncer, suivi);
    retenirLaSoumission(champ, resolution, annoncer, suivi);
    return resolution;
  }

  /** Point d'entrée de la page : attend le document, puis branche le défi. */
  function demarrer(fenetre) {
    var document = fenetre.document;
    var lancer = function () {
      brancher(document, calculateurPour(fenetre));
    };
    if (document.readyState === "loading") {
      document.addEventListener("DOMContentLoaded", lancer);
    } else {
      lancer();
    }
  }

  return {
    sha256Hex: sha256Hex,
    calculateurWebCrypto: calculateurWebCrypto,
    calculateurPour: calculateurPour,
    resoudre: resoudre,
    brancher: brancher,
    demarrer: demarrer
  };
});
