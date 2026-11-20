# ADR 0028 — Export PDF balisé produit par Apache PDFBox, police Noto Sans incorporée

- **Statut :** Accepté (mis en œuvre par ST-08 bis) · **Date :** 2026-11-19, révisé le 2026-11-20 · **Story :** [ST-08 bis](../SQO-2627-034-L_Dossier_Analyse/05_stories/ST-08-bis/01_story_et_analyse.md)

## Contexte
B.2.4 (obligatoire) et le critère 6 exigent l'export **PDF** en plus d'Excel, Word et CSV, déjà produits par Apache POI (ST-08). Le
document doit rester utilisable (texte copiable) et, comme toute production de la solution, accessible (SGQRI 008 3.0 : PDF balisé,
PDF/UA-1 visé). Le poste de développement travaille **hors ligne** : seule une bibliothèque déjà présente dans le dépôt Maven local
peut être retenue sans attendre un accès réseau. Présentes : PDFBox 2.0.31, 2.0.34, 3.0.2, 3.0.4, **3.0.8** (avec `pdfbox-io`,
`fontbox`, `commons-logging` 1.4.0) ; OpenPDF 1.3.30, 1.3.35, **2.0.3**. Absentes : iText, openhtmltopdf, Flying Saucer, veraPDF.

## Options
1. **Apache PDFBox 3.0.8** (Apache 2.0) : API de bas niveau ; balisage complet possible (arbre de structure, contenus marqués, arbre
   parent, artefacts, XMP) ; mise en page de tableau à écrire (~300 lignes). Précédent interne : un autre produit Vina produit déjà des
   rapports PDF/UA balisés avec PDFBox 3.0.8 et Noto Sans.
2. **OpenPDF 2.0.3** (LGPL / MPL) : tableaux de haut niveau (`PdfPTable`, en-têtes répétés) ; balisage partiel et peu maîtrisable
   (pas de contrôle fin de l'arbre de structure ni des artefacts) — PDF/UA difficile à atteindre ; licence à double régime à faire
   valider.
3. **iText 7/8** : balisage PDF/UA de premier ordre, mais licence **AGPL** ou commerciale, et absent hors ligne.
4. **HTML → PDF** (openhtmltopdf) : gabarits HTML/CSS commodes, balisage automatique ; absent hors ligne, dépendances lourdes.
5. **Conversion du DOCX** par LibreOffice sans interface : processus externe dans l'image, dépendance d'exploitation et temps de
   démarrage, balisage dépendant de la version installée.

## Décision
**Option 1 : PDFBox 3.0.8**, seule dépendance ajoutée, derrière la stratégie `FormatExport` (ST-08, règle 3).
- Police **Noto Sans** (SIL OFL 1.1), normale et grasse, incorporée en sous-ensemble (`PDType0Font`), ce qui fournit la table
  `ToUnicode` (copier-coller, accents) ; licence versée avec la police.
- Deux classes d'infrastructure : `MiseEnPagePdf` (colonnes, retour à la ligne, pages, en-têtes répétés, pied de page) et
  `StructurePdf` (catalogue marqué, `/Lang`, `DisplayDocTitle`, XMP `pdfuaid:part 1`, arbre de structure, artefacts).
- Placées dans `analytique/infrastructure/export/pdf` ; déplacées vers `commun/infrastructure/pdf` le jour où un second module exporte en
  PDF.

## Conséquences
- (+) Aucune dépendance réseau ; licence permissive ; contrôle complet du balisage (PDF/UA vérifiable par assertions sur le document).
- (+) Le PDF s'ajoute sans modifier les gestionnaires d'export (OCP) ; les règles d'export nominatif s'appliquent telles quelles.
- (−) Code de mise en page à maintenir et à tester (couverture par classe ≥ 96 %) ; pas de gabarit visuel modifiable par un tiers.
- (−) veraPDF n'étant pas disponible hors ligne, la conformité PDF/UA complète est vérifiée à la main sur échantillon avant le dépôt ;
  l'ajout de veraPDF aux tests reste à faire dès qu'un accès au dépôt central est possible.
- (−) La taille du fichier croît du sous-ensemble de police (quelques dizaines de Kio).

## Mise en œuvre (20 novembre 2026)
- Moteur de mise en page repris du produit Vina « fleet » (même bibliothèque, même balisage PDF/UA, ADR 0038 de ce produit) et placé
  dans `analytique/infrastructure/export/pdf/` : `PolicesPdf`, `StructurePdf`, `RedactionPdf`, `TableauMisEnForme`, `GrilleColonnes`,
  `Coupure`, `MetadonneesXmp`, `DocumentPdf`. `xmpbox` 3.x n'étant pas disponible hors ligne, le paquet XMP est écrit directement.
- Police : Noto Sans 2.015 (normale, grasse), licence SIL OFL 1.1 vérifiée dans la table `name` des fichiers, `OFL.txt` versé avec elle
  dans `backend/src/main/resources/polices/`.
- Orientation : portrait jusqu'à 5 colonnes, paysage au-delà (ST-08 bis, H-1) ; pied « Produit le … — Page n de m » en artefact, au
  fuseau de la plateforme (`pci.fuseau-horaire`, en attendant le fuseau par tenant).
