# ST-08 bis — Export PDF des rapports et des indicateurs

| Épopée | Modules | Exigences |
|---|---|---|
| Analytique | `analytique` (client et serveur) | B.2.4, critère 6 (extraction, 5 %), EF-009, Q-40 (répondue) ; SGQRI 008 3.0 (documents téléchargeables) |

## Récit
En tant que gestionnaire PCI, je veux exporter un résultat d'indicateur ou une liste de cas en PDF, afin de joindre un document fidèle
et non modifiable à un rapport de direction ou à un comité, tout en pouvant en copier le texte.

## Validation au regard du besoin
- **B.2.4** (obligatoire) : exports **Excel (obligatoire), Word, CSV et PDF**, « facilement utilisables et modifiables
  (couper/coller/filtrer/trier) ». ST-08 livre XLSX, DOCX, PPTX et CSV ; le PDF manque. **Q-40** confirme la liste des formats.
- **Critère 6** (15 %) : l'extraction en Excel, Word et **PDF** est évaluée.
- Le PDF ne se filtre ni ne se trie : ces usages restent ceux d'Excel et de CSV. Pour le PDF, « utilisable » signifie : texte
  **sélectionnable et copiable** (police incorporée avec table `ToUnicode`), tableaux lisibles, pagination.
- **SGQRI 008 3.0** s'applique aussi aux documents produits par la solution : le PDF est **balisé** (PDF/UA-1 visé) — langue, titre,
  arbre de structure, en-têtes de tableau, éléments de mise en page en artefacts.
- La règle 3 de ST-08 fait des formats des **stratégies d'export** (`FormatExport`) : ajouter le PDF n'exige aucune modification des
  gestionnaires (OCP).

## Hypothèses
| ID | Hypothèse |
|---|---|
| H-1 | Format de page **Lettre US** (8,5 × 11 po, usage québécois), **paysage** au-delà de 5 colonnes, portrait sinon. |
| H-2 | Contenu identique aux autres formats : titre, en-têtes et lignes de `TableauExportVue` ; la courbe épidémique graphique n'est pas exportée dans la version de base (voir règle 8). |
| H-3 | La police **Noto Sans** (licence SIL OFL 1.1, normale et grasse) est incorporée par sous-ensemble ; son fichier de licence accompagne la police dans les ressources. |

## Règles vérifiables
1. `PDF` est un format accepté partout où les autres le sont : export d'un résultat d'indicateur et export de cas (et, quand ST-16 b sera
   livrée, résultat ventilé). Format inconnu : 400 sur `format` (inchangé).
2. **Contenu** : titre traduit dans la langue de la requête (règle 13 de ST-08), en-têtes et lignes dans l'ordre du tableau ; aucune
   ligne omise ni tronquée — une cellule trop longue passe à la ligne ; un tableau trop long continue sur la page suivante avec ses
   en-têtes répétés.
3. **Pied de page** : date et heure de production (horloge injectée, fuseau du tenant), « Page n de m ». Aucun renseignement personnel
   dans l'en-tête, le pied de page, les métadonnées (`Title`, `Subject`, `Author` = nom du produit) ni le nom du fichier.
4. **Accessibilité** (PDF/UA-1 visé) : document marqué (`MarkInfo/Marked`), langue (`/Lang` fr-CA ou en-CA), titre affiché
   (`DisplayDocTitle`), métadonnées XMP avec `pdfuaid:part 1`, arbre de structure `Document › H1 › Table › TR › TH|TD` (TH avec
   `Scope=Column`), ordre de lecture = ordre de structure (`Tabs=S`), en-têtes répétés, pied de page et numéros en **artefacts**,
   police incorporée, contraste du texte ≥ 4,5:1 (noir sur blanc, en-têtes sur gris clair calculé).
5. **Copier-coller** : le texte extrait du PDF (par exemple par `PDFTextStripper`) restitue exactement titre, en-têtes et cellules, accents
   compris.
6. **Export nominatif** : mêmes règles que les autres formats — permission `analytique.exporter-nominatif`, motif, entrée
   `EXPORT_NOMINATIF` au journal de consultation **avant** la production ; sans la permission, export dé-identifié (pseudonymes).
7. Limites : celles des autres formats (nombre de lignes de l'export de cas) ; temps de production ≤ 2 s pour 5 000 lignes (SLO de
   l'export, à ajouter au tableau des SLO).
8. Hors version de base (**ST-08 bis b**) : courbe épidémique dessinée en vecteur (élément `Figure` avec texte de remplacement et tableau
   des valeurs), logo du tenant.

## Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** un résultat d'indicateur, **lorsque** je l'exporte en PDF, **alors** je reçois `application/pdf`, nommé sans renseignement personnel, dont le texte extrait contient le titre, la définition, le numérateur, le dénominateur et le taux. |
| CA-2 | **Étant donné** 600 cas à exporter, **lorsque** j'exporte en PDF, **alors** toutes les lignes sont présentes, sur plusieurs pages, chaque page reprend les en-têtes et porte « Page n de m ». |
| CA-3 | **Étant donné** un export en PDF, **lorsque** j'examine le document, **alors** il est balisé, porte la langue de la requête, son titre, un arbre de structure avec un tableau dont la première ligne est en `TH`, et le pied de page est un artefact. |
| CA-4 | **Étant donné** des libellés accentués (« Clostridioides difficile — éclosion »), **lorsque** je copie le texte du PDF, **alors** il est identique à la source. |
| CA-5 | **Étant donné** une utilisatrice sans `analytique.exporter-nominatif`, **lorsque** elle exporte la liste des cas en PDF, **alors** le document est dé-identifié ; avec la permission et un motif, l'entrée `EXPORT_NOMINATIF` est écrite. |
| CA-6 | **Étant donné** l'écran des rapports et celui des exports, **lorsque** j'ouvre le choix du format, **alors** « PDF » y figure (fr-CA et en-CA) et l'écran reste sans violation axe-core aux quatre largeurs. |
| CA-T | Un export PDF ne contient que les données du tenant du jeton ; un indicateur d'un autre tenant donne 404. |

## Conception ([ADR 0028](../../../adr/0028-bibliotheque-pdf-pdfbox.md))
- Bibliothèque : **Apache PDFBox 3.0.8** (Apache 2.0) — présente dans le dépôt Maven local avec ses dépendances (`pdfbox-io`,
  `fontbox`, `commons-logging`) : le travail hors ligne est possible. OpenPDF 2.0.3 est aussi présent, écarté (ADR 0028).
- `analytique/domaine/valeur/FormatFichier` : ajout de `PDF` (stratégie fermée du code).
- `analytique/infrastructure/export/adaptateur/PdfExportAdaptateur` (`FormatExport`) : mise en page (`MiseEnPagePdf` : marges, largeur
  des colonnes proportionnelle au contenu, retour à la ligne, saut de page avec en-têtes répétés), balisage (`StructurePdf` : catalogue
  marqué, langue, XMP, arbre de structure, arbre parent, artefacts). Les deux classes vivent dans
  `analytique/infrastructure/export/pdf/` ; si un second module exporte en PDF (préfactures, preuves d'audit), elles migreront vers
  `commun/infrastructure/pdf` par un changement dédié.
- `TraductionExportAdaptateur` réutilisé (titre et en-têtes traduits) ; horloge par le port `Horloge`.
- Ressources : `backend/src/main/resources/polices/NotoSans-Regular.ttf`, `NotoSans-Bold.ttf`, `OFL.txt` (licence).
- `pom.xml` : dépendance `org.apache.pdfbox:pdfbox` (propriété `pdfbox.version` = 3.0.8) ; aucune autre.
- API : aucun nouveau point d'accès ; `format=PDF` sur `GET /api/v1/analytique/indicateurs/{id}/resultat/export` et
  `POST /api/v1/analytique/exports/cas` ; `produces` complété de `application/pdf` ; OpenAPI régénérée.
- Client : `FORMATS_EXPORT` et le type `FormatExport` du domaine analytique reçoivent `PDF` ; clés `analytique.exports.formats.PDF`
  (fr-CA « PDF (document) », en-CA « PDF (document) ») ; `useEnregistrerFichier` inchangé (extension issue du format).

## Tests
- Unitaires `PdfExportAdaptateur`, `MiseEnPagePdf`, `StructurePdf` : document relu par PDFBox — texte extrait (CA-1, CA-4), nombre de
  pages et en-têtes répétés (CA-2), catalogue (`Marked`, `Lang`, `DisplayDocTitle`, XMP `pdfuaid:part`), arbre de structure (H1, Table,
  TH en première ligne, `Scope`), artefacts du pied de page (CA-3), métadonnées sans renseignement personnel ; cellule plus longue que la
  colonne ; tableau vide (en-têtes seuls).
- Intégration API (Testcontainers) : export PDF d'un résultat et de cas, nominatif et dé-identifié (CA-5), isolation (CA-T), en-tête
  `Content-Type` et nom de fichier.
- Client : `ResultatIndicateur`, `PageExports` proposent PDF ; parité des traductions.
- E2E JSON `st08bis-pdf.spec.ts` : téléchargement d'un PDF, signature `%PDF-` et taille non nulle ; `ecrans.spec.ts` (rapports,
  exports) aux 4 largeurs.
- Validation PDF/UA externe : **veraPDF n'est pas dans le dépôt Maven local** ; le contrôle automatisé repose sur les assertions de
  structure ci-dessus, et une validation veraPDF (ou PAC) est faite à la main sur un échantillon avant le dépôt, consignée au bilan.
- JMeter `st08bis` : export PDF de 5 000 cas (règle 7).

## Points d'attention
- La police Noto Sans n'est pas encore dans `backend/src/main/resources` : une copie existe sur le poste (produit Vina « fleet », mêmes
  fichiers et `OFL.txt`) ; vérifier la version et la licence avant de la verser au dépôt.
- Le paysage au-delà de 5 colonnes (H-1) est une hypothèse de lisibilité : à valider sur l'export de cas le plus large.

## Bilan ST-08 bis (20 novembre 2026, version de base, ADR 0028 acceptée)
- `FormatFichier.PDF` et `PdfExportAdaptateur` (stratégie `FormatExport`, aucun gestionnaire modifié — OCP) : rapport tabulaire balisé
  (PDF/UA visé : catalogue marqué, `/Lang` de la requête, titre affiché, XMP `pdfuaid:part 1`, arbre `Document › H1 › Table › TR ›
  TH|TD`, `TH` de portée colonne, `Tabs=S`, arbre parent), en-têtes répétés en artefact, pied « Produit le … — Page n de m » en
  artefact, police Noto Sans 2.015 incorporée en sous-ensemble (texte extractible, accents compris), Lettre portrait jusqu'à 5 colonnes,
  paysage au-delà.
- Moteur de mise en page repris du produit Vina « fleet » (même conception, ses tests portés) dans
  `analytique/infrastructure/export/pdf/` ; `application/pdf` déclaré ; export nominatif et dé-identification inchangés (CA-5).
- Client : format « PDF (document accessible) » dans les rapports et les exports (fr-CA, en-CA).
- Écarts assumés : validation veraPDF ou PAC non outillée hors ligne — à faire à la main sur un échantillon avant le dépôt ; courbe
  épidémique dessinée et logo du tenant : ST-08 bis b ; fuseau de la plateforme (fuseau par tenant non disponible) ; le test E2E vit dans
  `st08-indicateurs.spec.ts` (réutilise la préparation de ST-08) plutôt que dans une spécification distincte.

| Porte | Résultat |
|---|---|
| Backend `verify` | **Vert** : 2 766 tests, 0 échec ; seuils agrégé, par classe et domaine tenus ; OpenAPI régénéré |
| Frontend `verifier` | **Vert** : 820 tests ; 100 % lignes ; seuils par fichier atteints |
| E2E `st08-indicateurs`, `ecrans` (quatre largeurs) | **168/168** |
| Suite E2E complète, PIT, Stryker, JMeter `st08bis` | **Non exécutés** (cadence) |
