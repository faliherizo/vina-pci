# Santé Québec Outaouais

## ADDENDA 01

**À L’ATTENTION DE TOUS LES SOUMISSIONNAIRES**

**OBJET :** Appel d’offres SQO-2627-034-L – Acquisition d’une solution informatique en prévention et contrôle des infections

**Gatineau, le 19 novembre 2026**

Mesdames,  
Messieurs,

Le présent addenda, ainsi que les documents mentionnés ci-dessous, font partie intégrante des documents de l’appel SQO-2627-034-L et doivent être lus conjointement avec les documents initiaux. Ils ont préséance en cas de contradiction.

Les **SOUMISSIONNAIRES** sont priés de tenir compte des réponses aux questions suivantes :

---

### Question 1
**La solution pourra-elle être hébergée dans une infrastructure contrôlée par Santé Québec Outaouais ?**

**Réponse :** Oui, absolument, dans notre infrastructure, à l’interne.

### Question 2
**Le contrat indique qu’aucun sous-contrat n’est autorisé. Cette restriction s’applique-t-elle également aux ressources professionnelles de l’éditeur lorsque le soumissionnaire agit à titre de partenaire ou d’intégrateur de la solution ?**

**Réponse :** Oui, sous réserve des dispositions contractuelles applicables. Le recours aux ressources professionnelles de l’éditeur peut être permis lorsque le soumissionnaire agit à titre de partenaire ou d’intégrateur. Le soumissionnaire demeure toutefois pleinement responsable de l’exécution du contrat. Tout sous-traitant susceptible d’accéder à des données confidentielles doit préalablement être autorisé par l’organisme public et respecter les mêmes exigences de sécurité et de protection des renseignements.

### Question 3
**Les fournisseurs des systèmes existants (LGI, Médisolution et INSPQ) fourniront-ils la documentation technique et l’assistance requises pour la mise en place des interfaces demandées ?**

**Réponse :** Les interfaces avec nos systèmes d’admission seront développées par notre équipe d’intégration. Pour les systèmes spécialisés, nous solliciterons les fournisseurs concernés lors de la mise en place des interfaces.

### Question 4
**Pouvez-vous préciser le volume approximatif de données historiques à migrer ainsi que le nombre d’années de données devant être conservées dans la nouvelle plateforme ?**

**Réponse :** Il y aura chargement des données de 2 ans pour nos systèmes d’admission (clinibase, clinibase CI et SICHELD) à partir de eClinibase.

La solution doit permettre de paramétrer et d’appliquer les règles de conservation, d’archivage et de disposition des renseignements conformément au calendrier de conservation en vigueur de Santé Québec et aux exigences légales et réglementaires applicables aux renseignements de santé et de services sociaux. Elle doit permettre de distinguer les règles de conservation applicables aux données cliniques, aux données de surveillance PCI, aux données administratives et aux journaux d’audit, et assurer la traçabilité de toute opération d’archivage ou de disposition.

### Question 5
**Outre les 20 utilisateurs PCI identifiés, devons-nous prévoir des accès supplémentaires pour d’autres groupes d’utilisateurs, gestionnaires ou utilisateurs en consultation ?**

**Réponse :** Non.

### Question 6
**Pourriez-vous confirmer la date cible de mise en production pour la phase 1 ainsi que la période prévue pour les essais d’acceptation ?**

**Réponse :** Début d’implantation de la solution entre janvier et mars 2027.

### Question 7
**Les interfaces GIC (bloc opératoire), Renal insight (hémodialyse) et Medurge (urgences) sont-elles attendues pour les dénominateurs des infections de sites opératoires, des bactériémies en hémodialyse et l’attribution nosocomiale ?**

**Réponse :** Pas d’interface obligatoires, mais souhaitable.

### Question 8
**Quels volumes et quelles profondeurs d’historique faut-il charger pour chaque système marqué « données à charger : Oui » (seul Clinibase CI précise 2 ans) et pour le système maison ?**

**Réponse :** Il y aura chargement des données de 2 ans pour nos systèmes d’admission (clinibase, clinibase CI et SICHELD) à partir de eClinibase. Aucun chargement pour les autres.

### Question 9
**Un environnement de formation distinct est-il attendu (cité par les facteurs de rendement, absent du Devis) ?**

**Réponse :** Oui, comme spécifié au critère B.1.15, pour tester et former des utilisateurs.

### Question 10
**Quels standards et transports ESV2 impose-t-il (HL7 v2.x, FHIR R4, MLLP, HTTPS) et qui opère les routes ?**

**Réponse :** HL7. Les interfaces avec nos systèmes d’admission seront développées par notre équipe d’intégration. Pour les systèmes spécialisés, nous solliciterons les fournisseurs concernés lors de la mise en place des interfaces.

### Question 11
**Le microbiologiste a-t-il besoin d’une licence et de quels droits (consultation, annotation, validation microbiologique) ?**

**Réponse :** Même accès que les conseillères en PCI.

### Question 12
**Comment lire le tableau des licences (20 utilisateurs ; 16 « hôpitaux » ; 12 « CHSLD ») : licences nommées, concurrentes, par type de milieu ?**

**Réponse :** Il y aura 20 utilisateurs en tout. Dépendamment de la configuration des licences (s’il y a lieu), il faut considérer que certaines conseillères doivent avoir autant une licence CH que CHSLD car elles travaillent dans les 2 endroits.

### Question 13
**CT-3.02 annonce « trois versements » mais en énumère quatre (15/30/30/25) : confirmez-vous les quatre jalons ?**

**Réponse :** Je confirme les quatre jalons.

### Question 14
**La collecte du NAS est-elle requise par un programme PCI ou par un échange (SI-SPIN, ESV2) ? Sinon, confirmez-vous que le NAM et le numéro de dossier suffisent (principe de nécessité, CT-10.15.03 a) ?**

**Réponse :** Non, le NAS n’est pas nécessaire. Le NAM de la RAMQ et le numéro de dossier suffisent.

### Question 15
**Quelles données démographiques du patient sont nécessaires aux surveillances (sexe, date de naissance, langue, date de décès, code postal pour les analyses régionales) ?**

**Réponse :** Données nécessaires sur la plateforme SI-SPIN pour les suivis provinciaux : DDN, numéro de dossier, sexe.

### Question 16
**L’interdiction de sous-contrat (RG-1.06.24, CT-10.04.01) vise-t-elle l’hébergement infonuagique d’un tiers (fournisseur de centre de données certifié) et les licences de composants tiers ? Quels hébergeurs et régions sont autorisés (CT-10.15.03 d iii) ?**

**Réponse :** Une solution infonuagique privée ou publique est prévue, avec le modèle SaaS privilégié et doit respecter les exigences du MCN/Conseil du Trésor. La solution et l’ensemble des données doivent demeurer au Canada. Pour les sites d’hébergement, le Québec doit être privilégié, sinon le Canada. Vous référez au document : EXI02_ExigencesTechnologiques AC_V1.10 de Santé Québec.

### Question 17
**Quels systèmes sources, volumes de données et workflows doivent être intégrés, et quelles responsabilités de validation clinique restent à vos équipes ?**

**Réponse :** Les systèmes sources sont clairement précisés dans l’appel d’offres. Les volumes et les flux de données sont importants, puisque le projet touche une vingtaine de nos installations, dont les hôpitaux, les CHSLD et les cliniques externes.

La validation clinique sera assurée par les équipes cliniques désignées de notre établissement, en collaboration avec les équipes TI et le fournisseur. Elle visera à confirmer l’exactitude et l’intégralité des données présentées, ainsi que l’adéquation des flux de travail aux besoins cliniques. La responsabilité de l’approbation clinique préalable à la mise en service de la solution demeurera celle de notre établissement.

---

Veuillez tenir compte de ces modifications dans la préparation de votre soumission.

Un nouvel addenda vous sera transmis afin de répondre aux autres questions qui nous ont été soumises.

**Caroline Blais**  
Agente d’approvisionnement  
Caroline_blais@ssss.gouv.qc.ca

---

*Santé Québec Outaouais — Gatineau (Québec) J8T 8B7*
