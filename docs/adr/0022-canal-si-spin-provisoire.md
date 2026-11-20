# ADR 0022 — Canal SI-SPIN provisoire : document JSON et accusé synchrone, derrière le port du canal

- **Statut :** Accepté (provisoire, à réviser avec Q-07) · **Date :** 2026-11-18

## Contexte
ST-07 a a livré la boîte d'envoi (préparation transactionnelle, distribution planifiée, reprise, exception) avec un canal SI-SPIN
déclaré « non configuré ». Le contrat d'interface SI-SPIN, les standards ESV2 et le mode d'authentification ne sont pas fournis (Q-07).
L'éditeur demande une version de base fonctionnelle sans attendre la réponse.

## Options
1. Attendre Q-07 : aucune transmission possible, EF-010 et EF-011 non démontrables.
2. Implanter un format ESV2 supposé (HL7 v2, CDA) : risque élevé de se tromper de standard ; reprise coûteuse.
3. **Format JSON provisoire et accusé synchrone**, derrière le port `CanalTransmission` existant : la boîte d'envoi, la reprise et
   l'exception sont déjà éprouvées ; seul l'adaptateur change quand le contrat arrive.

## Décision
Option 3.
- Adaptateur `CanalSiSpinAdaptateur` : POST HTTPS du document `pci-si-spin/0` vers `pci.transmission.si-spin.adresse`, jeton porteur
  `pci.transmission.si-spin.jeton` (variable d'environnement de l'exploitation), délai `pci.transmission.si-spin.delai`.
- Sans adresse : issue « non configurée » (comportement de ST-07 a). 2xx + `ACCEPTE` → acceptée ; `REFUSE` ou 4xx → refusée avec le
  motif rendu ; 5xx, délai, erreur réseau, réponse illisible → indisponible (reprise 2ⁿ minutes, au plus 24 h).
- Le document ne porte que des identifiants internes et des dates : la traduction en codes officiels passera par les correspondances
  du tenant (MT-04) quand le contrat les nommera.

## Conséquences
- (+) Transmission démontrable de bout en bout avec un SI-SPIN simulé ; aucune modification de la boîte d'envoi.
- (−) Format et accusés hypothétiques : l'adaptateur sera réécrit à la réception du contrat (Q-07) ; le numéro de format permet à SI-SPIN
  de rejeter explicitement une version non reconnue.
- (−) Accusés asynchrones (ESV2) non couverts ; ils exigeront un point d'entrée authentifié pour le système externe (nouvel ADR).

## Révision du 19 novembre 2026 (addenda 01)
- A-10 : ESV2 impose **HL7** ; le document JSON `pci-si-spin/0` est remplacé par un **message HL7 v2 provisoire** (ST-07 c). Le port
  `CanalTransmission`, la boîte d'envoi, la reprise et les accusés restent inchangés ; l'accusé est lu dans le segment `MSA` (AA accepté,
  AE ou AR refusé avec le texte `MSA-3`).
- A-15 : la charge transmise comprend la **date de naissance**, le **numéro de dossier** et le **sexe**, lus auprès du module patient au
  moment de l'envoi (port publié), jamais stockés dans la boîte d'envoi ni journalisés.
- Transport : HTTPS conservé en attendant Q-51 (MLLP possible par un second adaptateur, sans changer le reste).

## Mise en œuvre de la révision (20 novembre 2026, ST-07 c)
- `CasDecide` et la charge de la boîte d'envoi portent l'identifiant **interne** du patient (UUID opaque) ; dossier, date de naissance et
  sexe sont lus par le port publié `DonneesDeclarationPatient` au moment de l'envoi, jamais stockés.
- Le port `CanalTransmission` gagne `estConfiguree` : sans adresse SI-SPIN, rien n'est lu ni divulgué (la transmission attend).
- Avant l'envoi, l'événement `DonneesPatientTransmises` est consigné au journal de consultation (nature `TRANSMISSION_EXTERNE`, acteur
  `plateforme.transmission`), de façon synchrone : sans preuve, pas d'envoi.
- Message `ORU^R01` v2.5 par défaut (`PCI_SI_SPIN_VERSION_HL7`, `PCI_SI_SPIN_TYPE_MESSAGE`), `Content-Type: x-application/hl7-v2+er7`,
  valeurs échappées ; accusé `MSA` (`AA`/`CA` acceptée ; `AE`/`AR`/`CE`/`CR` exception avec `MSA-3`).
