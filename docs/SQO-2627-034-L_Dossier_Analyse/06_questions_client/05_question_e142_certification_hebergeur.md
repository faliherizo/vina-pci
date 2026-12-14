# Certification de sécurité de l'hébergeur — B.10.2 et réponse 142 (addenda 05)

**Appel d'offres SQO-2627-034-L — Acquisition d'une solution informatique en prévention et contrôle des infections**\
**À l'attention de** : la gestionnaire du dossier, Santé Québec Outaouais (Régie 1.03.01)\
**De** : Vina IT Solution inc. — **14 décembre 2026**

Nous savons qu'une question reçue 5 jours ouvrables ou moins avant l'ouverture du **22 décembre 2026 à 10 h** peut être ignorée.
Nous vous la transmettons donc aujourd'hui. Pour qu'une absence de réponse ne bloque pas la soumission, chaque question indique
l'hypothèse que nous retiendrons.

## 1. Contexte

- **B.10.2** (obligatoire, au dépôt) : « Le SOUMISSIONNAIRE doit avoir obtenu une certification conforme aux exigences du marché
  (ISO-IEC 27001, Conformité FedRAMP ou PBMM, CSA niveau 2, AICPA SOC2 Type II). »
- **Réponse 142** (addenda 05) : pièces attendues du fournisseur : « architecture complète, flux de données, matrice de contrôles,
  rapport de tests d'intrusion, certifications ISO, etc. »
- **SQ-EXI02** (addenda 03) : la norme ISO 27001 y sert de référence « pour le rehaussement des infrastructures ».

La solution est un service infonuagique (SaaS). Elle est hébergée exclusivement sur **Microsoft Azure**, dans la région
**Canada Est (Québec)**, pour garder les données au Québec. Nous ne gérons aucun centre de données.

## 2. Pourquoi la certification de l'hébergeur répond à l'exigence

1. **Les certifications énumérées à B.10.2 sont celles d'un service infonuagique.** FedRAMP, PBMM et CSA STAR évaluent une
   plateforme infonuagique, ses centres de données et son exploitation. Pour une solution SaaS, c'est l'hébergeur qui porte ces
   contrôles : la sécurité physique, les réseaux, l'hyperviseur, les services de base de données et la gestion des clés.
2. **Microsoft Azure détient chacune des familles de certifications citées.** Les certificats et attestations en vigueur sont
   joints à la soumission, tels que publiés par Microsoft sur son portail de conformité (*Service Trust Portal*) :
   - ISO/IEC 27001 (système de management de la sécurité de l'information), avec ISO/IEC 27017 (services infonuagiques) et
     ISO/IEC 27701 (renseignements personnels) ;
   - AICPA SOC 2 Type II ;
   - CSA STAR, niveau 2 (certification) ;
   - évaluation du Centre canadien pour la cybersécurité au niveau **Protégé B** (profil PBMM), et FedRAMP.
3. **Le périmètre certifié couvre notre hébergement.** Les certificats ISO de Microsoft visent nommément la région
   Canada Est (Québec), ainsi que les services utilisés par la solution : machines virtuelles et conteneurs, bases de données
   gérées, coffre de clés (*Key Vault*), surveillance.
4. **Le référentiel de l'organisme vise lui-même l'infrastructure.** SQ-EXI02 cite ISO 27001 « pour le rehaussement des
   infrastructures » : c'est précisément la couche que l'hébergeur certifie.
5. **La part qui revient à Vina est documentée et vérifiable.** Une **matrice de responsabilité partagée** est jointe à la
   soumission. Elle indique, contrôle par contrôle, ce que couvre la certification d'Azure et ce que Vina met en œuvre
   elle-même au niveau de l'application. Vina y décrit notamment :
   - **Chiffrement**
     - nom, prénom et identifiants des usagers chiffrés (AES-GCM, une clé par organisme) ;
     - recherche par empreinte, sans déchiffrement.
   - **Isolation des organismes** : isolation au niveau des lignes de la base de données, imposée par la base elle-même.
   - **Accès**
     - authentification multifacteur ;
     - autorisations refusées par défaut et vérifiées à chaque requête.
   - **Traçabilité**
     - journal de consultation distinct du journal applicatif ;
     - transmission des journaux au SIEM.
   - **Vérification**
     - tests d'intrusion, dont le rapport est joint ;
     - analyse des vulnérabilités des composants.

   Cette matrice est aussi la « matrice de contrôles » demandée à la réponse 142.

## 3. Questions

| N° | Question | Sans réponse, nous retenons |
|---|---|---|
| Q-124 ★ | Pour **B.10.2**, la certification **ISO/IEC 27001** (ou SOC 2 Type II, CSA STAR niveau 2, PBMM) de l'**hébergeur infonuagique** sur lequel la solution est exclusivement hébergée, jointe avec la matrice de responsabilité partagée, satisfait-elle l'exigence ? | Oui : la certification de Microsoft Azure, dont le périmètre couvre la région Canada Est et les services utilisés, satisfait B.10.2. |
| Q-125 | Pour la **réponse 142**, les pièces suivantes suffisent-elles : les certificats et attestations en vigueur d'Azure, la matrice de responsabilité partagée et notre rapport de tests d'intrusion ? Les **rapports d'audit** de l'hébergeur (SOC 2 Type II, déclaration d'applicabilité ISO) sont-ils aussi attendus ? | Certificats, matrice et rapport joints à la soumission. Les rapports d'audit de Microsoft, diffusés sous entente de confidentialité, vous seront remis sur demande pendant la période de vérification. |
| Q-126 | Si la certification de l'hébergeur ne suffisait pas, quelles **pièces complémentaires** accepteriez-vous de Vina pour la couche applicative (par exemple une attestation d'un tiers sur la matrice de contrôles) ? | Sans objet si Q-124 est acceptée. |
