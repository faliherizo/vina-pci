# ADR 0042 — Journalisation acheminée vers le SIEM par le collecteur de l'hébergement

- **Statut :** Accepté (4 décembre 2026) · **Story :** [ST-40](../SQO-2627-034-L_Dossier_Analyse/05_stories/ST-40/01_story_et_analyse.md)

## Contexte
> Addenda 05 (11 décembre 2026) : le gabarit SQ-EXI02 ne s'applique plus. La décision demeure : elle sert la journalisation et la
> sécurité du devis (B.9, B.10) et la détection des incidents ; elle ne découle plus d'une exigence du gabarit.

L'addenda 03 (SQ-EXI02 § 6.3) exigeait que **toute la journalisation** soit envoyée dans un SIEM paramétré pour Santé Québec, analysée
pour suivre la santé de la solution, avec des alertes au prestataire quand les seuils sont dépassés. Le journal applicatif est déjà
du JSON ECS sur la sortie standard (MT-02 bis). En revanche, les faits de sécurité des journaux de preuve (consultations sensibles,
démasquages, exports nominatifs, transmissions, événements de sécurité) ne sont qu'en base, et les refus 401 et 403 ne sont pas
journalisés. Le produit SIEM de Santé Québec et l'hébergement retenu ne sont pas connus au dépôt.

## Options
1. **Envoi direct par l'application** (appender syslog TLS ou HTTPS vers le SIEM). Adresse, certificat et secret du SIEM vivent
   dans l'application. Il faut une file et des reprises pour ne pas bloquer les requêtes ni perdre d'entrées pendant une panne du
   SIEM. Un appender propre à chaque produit SIEM (Sentinel, Splunk, QRadar…).
2. **Sortie standard en JSON ECS, acheminée par le collecteur de l'hébergement** (agent de l'infonuagique, Fluent Bit, Vector).
   L'application ignore le SIEM. Le collecteur gère la mise en tampon, les reprises, le chiffrement et le connecteur du produit. Les
   faits de sécurité rejoignent ce flux dans un journal dédié, étiquetés.
3. **Export périodique des journaux de preuve** (lot vers le SIEM) : différé, ne couvre pas le journal applicatif, et c'est une
   seconde voie à exploiter.

## Décision
**Option 2.**
- Un seul flux : le journal applicatif JSON ECS (format `ecs` de Spring Boot). Il porte `service.name` (`spring.application.name`),
  `service.version` (manifeste du jar) et `service.environment` (`PCI_ENVIRONNEMENT`).
- Les faits de sécurité vont dans le journal `JournalSiem`, étiquetés **`SIEM`** (`tags`), en champs ECS : `event.kind`,
  `event.category`, `event.action`, `event.outcome`, `organization.id` (tenant), `user.id` (sujet). Ils sont écrits par
  `JournalSiem` (commun) depuis l'écouteur de chaque module propriétaire du fait (`ConsultationSiemEcouteur` en audit,
  `EvenementSecuriteSiemEcouteur` en incident, `MessageEnExceptionSiemEcouteur` en intégration), **après la validation** de la transaction du fait, et depuis
  le traitement des refus 401 et 403 (`TraitementRefusAcces`).
- Ni renseignement personnel, ni contenu : aucun patient, aucune valeur d'identifiant, aucun motif saisi, aucun chemin de requête.
- Acheminement, filtrage et règles d'alerte se règlent dans le collecteur et le SIEM ([procédure](../exploitation/siem.md)).

## Conséquences
- **+** Aucun secret ni adresse SIEM dans l'application. Le changement de produit SIEM ne touche pas le code. Une panne du SIEM ne
  ralentit pas les requêtes.
- **+** Le SIEM reçoit, dans le même flux, le journal applicatif corrélé (corrélation, tenant, opération) et les faits de sécurité.
- **−** L'hébergement doit fournir un collecteur. Toutes les cibles envisagées en ont un : agent Azure Monitor, Fluent Bit sur
  Kubernetes, journald.
- **−** Une entrée écrite entre la validation du fait et un arrêt brutal du processus peut être perdue avant la collecte. La preuve
  reste en base (journal de consultation), qui fait foi.
