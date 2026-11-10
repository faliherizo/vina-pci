# Devis technique

> Transcription textuelle du PDF source. Les tableaux et schémas peuvent nécessiter une vérification visuelle dans le PDF original.

```text
Santé Québec Outaouais

            Document d’appel d’offres

            Acquisition d’une solution informatique
            en prévention et contrôle des infections
            Présenté par : Ser vice de prévention et contrôle des infections, direction générale

            Date : 4 novembre 2026
Table des matières
TABLE DES MATIÈRES ............................................................................................................................................. 1
CONTEXTE ET DESCRIPTION GÉNÉRALE .............................................................................................................. 2
OBJECTIFS DU PROJET D’ACQUISITION D’UN SYSTÈME INFORMATIQUE EN PCI ........................................... 3
   Équipe de PCI .................................................................................................................................................................................................. 3
   Meilleures pratiques ..................................................................................................................................................................................... 3
   Équipes cliniques ............................................................................................................................................................................................ 3
   Clientèle ............................................................................................................................................................................................................. 3
   Organisationnel .............................................................................................................................................................................................. 3
   Gestion ............................................................................................................................................................................................................... 4
OBJECTIFS DE L’APPEL D’OFFRES.......................................................................................................................... 4
CONFORMITÉ.......................................................................................................................................................... 6
EXIGENCES TECHNIQUES MINIMALES ................................................................................................................. 7
   Solution de PCI ............................................................................................................................................................................................... 7
   Techniques (administratives et technologiques) ............................................................................................................................... 7
   Interfaces (Interopérabilité)........................................................................................................................................................................ 7
LICENCES LOGICIELLES .......................................................................................................................................... 8
   Utilisateurs / licences PCI ............................................................................................................................................................................ 8
EXIGENCES D’IMPLANTATION .............................................................................................................................. 9
   Rôles .................................................................................................................................................................................................................... 9
CONTRAT DE SOUTIEN ........................................................................................................................................ 14
CONTENU MINIMAL À INCLURE DANS LA SOUMISSION ................................................................................ 14
MODALITÉS DE DÉCAISSEMENT ......................................................................................................................... 14
ANNEXE 1 – DESCRIPTION DE L’ENVIRONNEMENT TECHNOLOGIQUE DE SANTÉ QUÉBEC OUTAOUAIS ... 16
ANNEXE 2 - SCHÉMA D’ARCHITECTURE DE SANTÉ QUÉBEC OUTAOUAIS ..................................................... 18
ANNEXE 3 - SCHÉMA DES INTERFACES (DTBI) .................................................................................................. 19
ANNEXE 4 - SPÉCIFICATIONS DES SYSTÈMES INTERFACÉS (DTBI) .................................................................. 20
ANNEXE 5 – NIVEAUX DE SERVICES ATTENDUS ............................................................................................... 21
ANNEXE 6 – GLOSSAIRE ...................................................................................................................................... 22
Santé Québec Outaouais

Contexte et description générale
Le service PCI de Santé Québec Outaouais dessert l’ensemble des installations de la région. La région compte 7
centres hospitaliers, 14 CHSLD et 1 centre de réadaptation en déficience physique. Le service de PCI est responsable
d’assurer un ensemble de surveillance, de suivis afin de réduire la transmission des infections nosocomiales.

La surveillance est donc au cœur des programmes de PCI. Elle repose sur un processus continu de collecte,
d’analyse et d’interprétation des données, lesquelles doivent être accessibles en temps opportun pour soutenir
l’amélioration des pratiques.

La pandémie de COVID-19 a révélé les limites des outils de surveillance internes, soulignant l’importance
d’optimiser la détection et d’automatiser la collecte de données afin d’assurer une traçabilité efficace et d’améliorer
les soins. Actuellement, l’outil informatique utilisé ne répond pas à ce besoin. En effet, le logiciel est désuet, il est
impossible de le modifier et il est monté sur un serveur qui n’est plus supporté. Ainsi, plusieurs usagers ne peuvent
être inscrits et suivis adéquatement.

Actuellement, l’équipe de PCI assure plusieurs surveillances (C. diff, bactériémies, BMR, éclosions, virus
respiratoires, infections liées aux cathéters, etc.). La saisie multiple des données (localement et à l’INSPQ) est
chronophage et mobilise des ressources pouvant être mieux utilisées. Le contexte des soins de santé et les besoins
de la population évoluent. Il est essentiel pour le service de PCI d’avoir une solution informatique capable d’évoluer,
de s’adapter et de répondre aux besoins changeants de la population.

Ainsi, l’acquisition d’une solution informatique est essentielle pour optimiser l’utilisation des ressources, simplifier
la gestion régionale de la PCI en Outaouais et améliorer la qualité et la sécurité des soins. Elle facilitera également
la production rapide de rapports pour les programmes obligatoires, notamment les BMR, infections respiratoires,
C. diff., bactériémies, ainsi que d’avoir des données pour permettre une gestion adéquate des situations à risque.

Le service de PCI utilise actuellement un logiciel "maison" complètement vétuste (créé en 2005) avec des fonctions
limitées et qu'il n'est plus possible de mettre à jour. Il est donc impossible d’ajouter les nouvelles installations de
Santé Québec Outaouais dans l’applicatif. Le suivi de ces milieux est donc fait entièrement manuellement. De plus,
le serveur sur lequel l'applicatif est monté n'est plus supporté, ce qui comporte un risque de sécurité informatique
pour Santé Québec Outaouais. Le risque est très grand que le serveur ou l'applicatif tombe en panne complète et
que la compilation des données retourne à un mode complètement manuel.

Document d’appel d’offres SQO-2627-034-L -                                                                     2
Acquisition d'une solution informatique en prévention et contrôle des infections
Santé Québec Outaouais

Objectifs du projet d’acquisition d’un
système informatique en PCI

Équipe de PCI
Augmentation de l’efficience de l’équipe de PCI :
    •   Augmentation du nombre de surveillances effectuées.
    •   Amélioration de la validité et de la fiabilité des données en éliminant les multiples retranscriptions.
    •   Meilleure utilisation de l’expertise clinique dans les autres volets du travail de l’équipe (développement
        de protocoles, rencontre d’équipe, audits, formation).

Meilleures pratiques
Avec l’utilisation d’un tel système d’information, le temps récupéré permettra d’innover dans les façons de travailler
et d’améliorer les pratiques de prévention des infections des équipes de soins.

Équipes cliniques
Le système permettra l’accès aux données en temps réel pour les gestionnaires des unités de soins afin de leur
permettre de suivre rigoureusement leurs infections nosocomiales et d’être proactifs (amélioration qualité).

Clientèle
Le système permettra l’identification rapide d’infections reliées à des pathogènes transmissibles et/ou de plusieurs
cas d’infection aux mêmes pathogènes qui pourraient se retrouver dans différentes unités de soins (ex. : début
d’éclosion) et ainsi permettre la détection de problèmes.

Organisationnel
Le système permettra d’intégrer les priorités organisationnelles d’amélioration continue et de technologie de
l’information ainsi que permettre de poursuivre les actions vers l’obtention de notre mission universitaire :

Document d’appel d’offres SQO-2627-034-L -                                                                   3
Acquisition d'une solution informatique en prévention et contrôle des infections
Santé Québec Outaouais

    •   Promouvoir la culture d’assurance qualité d’amélioration continue actuellement développée à Santé
        Québec Outaouais.
    •   Prévention et promotion (les résultats d’analyse disponible plus rapidement serviront à intervenir auprès
        des équipes cliniques afin d’être proactif dans les interventions).
    •   Enseignement (le système d’information permettra de faire l’analyse des données plus rapidement et ceci
        contribuera au transfert de l’expertise vers les différents partenaires internes et externes).
    •   Recherche (les données plus facilement accessibles pourront servir à des fins de recherche).
    •   Adéquation avec les orientations de Santé Québec et de Santé Québec Outaouais.

Gestion
Le « Plan d’action 2015-2020 de la PCI nosocomiale » du MSSS met en évidence plusieurs actions liées à la
surveillance. Dans ce cadre, chaque établissement doit se doter d’un programme structuré et en assurer l’évolution
continue, afin de permettre aux équipes de soins de suivre rigoureusement leurs taux d’infections par
département.
Or, dans un contexte où les décisions doivent être appuyées et les besoins clairement démontrés, la disponibilité
de données fiables, précises et validées devient essentielle. La crédibilité des interventions repose désormais sur
la qualité des indicateurs utilisés. Ainsi, des tableaux de bord reposant sur des données robustes et à jour doivent
être accessibles dans les plus brefs délais, autant pour les unités de soins que pour la haute direction de Santé
Québec Outaouais afin de soutenir des prises de décision éclairées, justifiées et opportunes.

Objectifs de l’appel d’offres
Santé Québec Outaouais désire acquérir une solution informatique qui permettra d’optimiser le temps des
conseillères en PCI pour faire la gestion et le contrôle des infections, et ce, dans toute la région de l’Outaouais.
Une gestion simplifiée et régionalisée grâce à une solution informatique unique permettra d’assurer des soins de
qualité et sécuritaires. Cette solution informatique permettra une amélioration de la sécurité et la qualité des soins
en facilitant le repérage des situations à risque (éclosions, contact des cas, retraçage des contacts, etc.). De plus,
elle devra permettre la production de rapports en lien avec les divers programmes obligatoires de surveillance des
infections facilement et disponible en temps opportun. Nous savons combien il est important d’avoir une donnée
de qualité, en temps voulu afin de prendre des décisions organisationnelles justifiées. Un nouveau logiciel nous
permettra, comme organisation, d’être plus proactifs et réactifs dans la prise de décision.

Il est entendu que l’appellation « solution » signifie le système d’aide à la décision et réfère selon le contexte au
système d’information ou solution dans le sens de plateforme logicielle. Santé Québec Outaouais désire se
procurer une solution et retenir les services du même soumissionnaire de service pour son implantation, soutien
et maintenance.

Les installations de Santé Québec Outaouais qui doivent accéder aux solutions sont les suivantes :

Document d’appel d’offres SQO-2627-034-L -                                                                  4
Acquisition d'une solution informatique en prévention et contrôle des infections
Santé Québec Outaouais

    •   Hôpitaux :
        o   Hôpital de Gatineau
        o   Hôpital de Hull
        o   Hôpital de Maniwaki
        o   Hôpital et CHSLD de Papineau
        o   Hôpital et CHSLD du Pontiac
        o   Hôpital et CHSLD Mémorial de Wakefield
        o   Hôpital en santé mentale Pierre-Janet.
        o   Centre de réadaptation en déficience physique motrice

    •   Milieux de vie :
        o   Centre d’hébergement Lionel-Émond
        o   Centre d’hébergement de la Petite-Nation
        o   MDAA Parc-de-la-Montagne
        o   MDAA de Masson-Angers
        o   Centre de réadaptation du Lac-Beauchamp
        o   Centre d’hébergement La Pietà
        o   CHSLD des Collines
        o   CHSLD du Pontiac
        o   Centre d’hébergement Ernest-Brisson
        o   Centre d’hébergement d’Aylmer
        o   Centre d’hébergement de la Vallée-de-la-Lièvre
        o   Centre d’hébergement de Gracefield
        o   Centre d’hébergement de Mansfield-et-Pontefract
        o   MDAA de Maniwaki.

Santé Québec Outaouais souhaite que la solution informatique puisse répondre aux aspects suivants :
    •   Assurer la surveillance prospective et en temps réel des infections nosocomiales panhospitalières associées
        à des germes spécifiques incluant, mais sans se limiter, DACD., colonisation et infections à SARM,
        colonisation et infections à ERV, colonisation et infections à EPC, bactériémies, influenza, gastroentérite,
        surveillance syndromique, et ce, pour toute la région.
    •   Assurer la surveillance des infections associées aux procédures de soins comme recommandé par Santé
        Québec, comme les pneumonies sous ventilateur, bactériémies sur cathéter en hémodialyse, infections
        urinaires sur cathéter, infections de sites opératoires, etc.
    •   Assurer la surveillance en temps réel des isolements en centre hospitalier et des transferts d’un usager en
        cours d’hospitalisation, et ce, régionalement.
    •   Assurer une aide à la gestion des éclosions tant en milieu de soins de courte durée qu’en milieux de soins
        de longue durée.

Document d’appel d’offres SQO-2627-034-L -                                                                 5
Acquisition d'une solution informatique en prévention et contrôle des infections
Santé Québec Outaouais

    •   Suivre des usagers/patients avec germes multirésistants (alerte porteurs) tout au long de son parcours
        dans Santé Québec Outaouais.
    •   Permettre une interopérabilité avec la plateforme SI-SPIN de l’INSPQ. Ce logiciel permet d’envoyer
        directement l’information en lien avec les surveillances provinciales demandées et évite la double saisie.
    •   Produire des rapports en temps réel (courbe épidémiologique, ligne du temps, taux d’infection par secteur
        et plus).
    •   Diminuer le temps de compilation de données statistiques.
    •   Suivre l’ensemble des infections et de leurs répartitions dans les différentes unités de soins.
    •   Avoir un accès web, sécuritaire et certifié RTSS.
    •   Permettre l’extraction de données vers la suite Microsoft (Word, Excel, PowerPoint, etc.).
    •   Uniformiser les pratiques de prévention et de surveillance en PCI.
    •   Permettre d’interagir avec les autres applications via avec la plateforme d’interopérabilité ESV2.
    •   Offrir une solution qui soit conviviale, intuitive et ergonomique facilitant son utilisation sans formation
        extensive.
    •   Répondre aux exigences en matière de sécurité de l’information et de la protection des renseignements
        personnels de Santé Québec et MCN.
    •   Être en adéquation avec les orientations de l’établissement notamment en offrant une solution en
        infonuagique.

Conformité
En plus de répondre à toutes les exigences obligatoires contenues dans les grilles de conformité, le
SOUMISSIONNAIRE doit démontrer que les fonctionnalités des solutions sont déployées et fonctionnelles dans le
délai mentionné dans la section Délais d’implantation et qu’il est en mesure de répondre à toutes les demandes
de Santé Québec Outaouais dans les délais requis.

Les solutions proposées par le SOUMISSIONNAIRE doivent répondre à tous les critères de conformité décrits selon
l’échéancier inscrit à la grille de conformité. Dans le cas où l’un des critères de conformité n’est pas satisfait, la
soumission sera déclarée automatiquement non conforme. Une case laissée sans réponse pour un critère est
considérée comme une non-conformité pour ce critère.

Document d’appel d’offres SQO-2627-034-L -                                                                   6
Acquisition d'une solution informatique en prévention et contrôle des infections
Santé Québec Outaouais

Exigences techniques minimales
Solution de PCI
La liste des fonctionnalités demandées est présentée à la grille de conformité. LE SOUMISSIONNAIRE doit respecter
le cadre ministériel sur les normes et pratiques de gestion en PCI nosocomiales. Ce cadre a pour but de préciser
les attentes ministérielles au regard de la mise en œuvre d’un programme structuré de surveillance des infections
nosocomiales en établissement de santé.
Pour plus de détail, veuillez consulter le lien suivant : La prévention et le contrôle des infections nosocomiales -
Cadre de référence à l'intention des établissements de santé et de services sociaux du Québec (gouv.qc.ca)

Techniques (administratives et technologiques)
La description de l’environnement technologique de Santé Québec Outaouais ainsi que la topologie de
l’architecture réseau à respecter sont représentées respectivement à l’annexe 1 du Devis technique « Description
de l’environnement technologique de Santé Québec Outaouais » et à l’annexe 2 du Devis technique « Topologie
de l’architecture réseau à respecter ». Le SOUMISSIONNAIRE devra inclure dans sa soumission l’ensemble des
schémas représentant l’architecture et la configuration matérielle de tous les environnements. La liste des
exigences techniques demandées est présentée à la section B de la grille de conformité.

Interfaces (Interopérabilité)
Sous toutes réserves, les interfaces avec les systèmes d’information suivants devront être développées et
configurées :
    •   eClinibase
    •   ERDV
    •   Clinibase CI (système d’admission/ADT volet hospitalier)
    •   Clinibase (système d’admission/ADT volet hébergement – MDAA)
    •   SICHELD (système d’admission/ADT volet hébergement – CHSLD)
    •   SIL-P (résultats laboratoires)
    •   Radimage (résultats de l’imagerie)
    •   Chargement initial du système maison « Service de protection des infections » - faisabilité à effectuer
    •   Toute autre interface recommandée par le SOUMISSIONNAIRE.

Document d’appel d’offres SQO-2627-034-L -                                                                 7
Acquisition d'une solution informatique en prévention et contrôle des infections
Santé Québec Outaouais

Le schéma préliminaire des interfaces est présenté à l’annexe 3 du Devis technique. Le soumissionnaire peut
également se référer à la section B.7 de la grille de conformité ainsi que l’annexe 4 du Devis technique «
Spécification des systèmes interfacés ».

Chaque partie assume les coûts liés aux interfaces relevant de son champ de responsabilité. À ce titre, le
SOUMISSIONNAIRE est responsable de tous les frais associés aux interfaces de réception des données, tandis
que Santé Québec Outaouais assume les frais liés aux interfaces d’envoi. Tous les coûts sous la responsabilité
du SOUMISSIONNAIRE doivent être intégrés à sa soumission et inscrits au bordereau de prix.

Licences logicielles
Le SOUMISSIONNAIRE doit déterminer le nombre de licences nécessaires selon la nature des licences offertes
(concurrentes ou nommées).
Le SOUMISSIONNAIRE est tenu de fournir les informations et prix pour le nombre de licences nécessaires, ainsi
que pour des tranches de licences additionnelles, advenant des besoins supplémentaires

Utilisateurs / licences PCI

       Types                  Types                  Nombre                    Nombre de           Nombre de
                                               d’utilisateurs pour          licences pour les   licences pour les
    d’utilisateur            d’accès
                                                    toutes les                  hôpitaux             CHSLD
                                                  installations
                                                 (Quantité approximative)

                       Création

Conseillères en PCI    Modification                       19                       15                  11
                       Validation
                       Création

Gestionnaire en PCI    Modification                        1                       1                   1
                       Validation

                                       Total              20                       16                  12

Document d’appel d’offres SQO-2627-034-L -                                                                  8
Acquisition d'une solution informatique en prévention et contrôle des infections
Santé Québec Outaouais

Exigences d’implantation
Rôles
Santé Québec Outaouais assume les méthodes d’utilisations suivantes. Le SOUMISSIONNAIRE devra décrire les
méthodes d’utilisations si elles sont différentes de celles-ci.

Pilotes et super utilisateurs
Le pilote d’application est responsable du bon fonctionnement du système et assume l’ensemble des tâches de
pilotage du système d’information. Il possède une connaissance approfondie de tous les aspects du système
d’information incluant sa configuration, son fonctionnement et ses limites. Il doit s'assurer que des processus sont
définis et respectés pour tous les aspects de gestion du système d'information (accès, soutien, documentation,
sécurité, etc.). De plus, le pilote responsable s'assure des impacts et des interactions possibles entre le système
d’information qu'il pilote et les autres systèmes d'information de l'organisation. Il offre des formations aux
nouveaux employés et assure le soutien de première ligne auprès des utilisateurs. Cette personne fait partie du
personnel de Santé Québec Outaouais.
Le super-utilisateur est délégué pour promouvoir une utilisation optimale des fonctionnalités du système et pour
soutenir les utilisateurs au besoin. Il possède une bonne maîtrise du système et collabore avec le pilote et le service
de la technologie de l’information pour valider les besoins du secteur et assurer les processus adéquats. Cette
personne fait partie du personnel de Santé Québec Outaouais.

Chargé de projet clinique (gestionnaire)
Un chargé de projet clinique est désigné pour gérer le projet dans son ensemble. Il participe à toutes les étapes
du projet. Il assure de fournir les ressources nécessaires au niveau clinique pour mener à bien le projet et approuve
tous les livrables.

Chargé de projet TI
Un chargé de projets TI accompagne l’équipe clinique et le fournisseur pour le déploiement de la solution. Il
coordonne les travaux TI en collaboration avec le gestionnaire de projet.

Administration de la solution (portion ordinateur personnel)
L’administrateur de l’application au niveau des ordinateurs personnels assure principalement la mise à niveau de
la solution sur les ordinateurs des utilisateurs, si une telle portion existe. Cette personne fait partie du personnel
de la DTBI de Santé Québec Outaouais.

Document d’appel d’offres SQO-2627-034-L -                                                                   9
Acquisition d'une solution informatique en prévention et contrôle des infections
Santé Québec Outaouais

Utilisateur
Toute personne de Santé Québec Outaouais de quelque catégorie d’emploi qui soit, de statut d’employé ainsi que
toute personne morale ou physique qui, par engagement contractuel ou autrement, utilise un système
d’information sous la responsabilité de l’organisme qui y a accès. Ces personnes sont les conseillères en PCI et le
microbiologiste. Cette connexion doit respecter les normes du RITM. Le SOUMISSIONNAIRE doit faire la demande
de tout décloisonnement et accès requis.

Soutien et mise à jour
En collaboration avec le fournisseur, l’équipe technique de Santé Québec Outaouais se rend disponible au moment
des mises à jour applicatives et/ou pour toutes autres demandes de collaboration. Pour ce faire, le
SOUMISSIONNAIRE devra obtenir un lien de Service F auprès de Santé Québec pour accéder à nos serveurs et
devra assumer les coûts associés.

Démonstration
Les SOUMISSIONNAIRES dont les soumissions ont été déclarées conformes seront appelés à faire une
démonstration de leurs solutions. La démonstration aura lieu après l’ouverture des soumissions à une date qui sera
confirmée ultérieurement. Le déroulement de la présentation sera de la façon suivante :
    •    Démonstration de la solution en PCI : 45 minutes suivies d’une période de questions de 20 minutes.
    •    Démonstration des critères techniques : 30 minutes suivies d’une période de questions de 15 minutes.

Pour que la soumission soit conforme, le SOUMISSIONNAIRE doit démontrer que les énoncés A et B de la grille
de conformité sont tous fonctionnels pour chacune des sections de celle-ci.
Une fois que l’évaluation de la qualité sera complétée par le « Comité de sélection des fournisseurs », l’adjudication
se fera au prix ajusté le plus bas et sera conditionnelle à la réussite de la période de tests et de validations d’une
durée de 30 jours ouvrables.

Déploiement complet
La séquence de mise en production à respecter pour le déploiement complet de la solution dans toutes les
installations de Santé Québec Outaouais suite à l’adjudication du contrat est la suivante :

Tableau 1 - Phases d’implantation souhaitées

                 Phase 1 - Hôpitaux                                       Phase 2 – Milieux de vie
•   Hôpital de Gatineau                                  •   Centre d’hébergement Lionel-Émond
•   Hôpital de Hull                                      •   Centre d’hébergement de la Petite-Nation
•   Hôpital de Maniwaki                                  •   MDAA Parc-de-la-Montagne
•   Hôpital et CHSLD de Papineau                         •   MDAA de Masson-Angers

Document d’appel d’offres SQO-2627-034-L -                                                                   10
Acquisition d'une solution informatique en prévention et contrôle des infections
Santé Québec Outaouais

•   Hôpital et CHSLD du Pontiac                         •   Centre de réadaptation du Lac-Beauchamp
•   Hôpital et CHSLD Mémorial de Wakefield              •   Centre d’hébergement La Pietà
•   Hôpital en santé mentale Pierre-Janet               •   CHSLD des Collines
•   Centre de réadaptation en déficience physique       •   CHSLD du Pontiac
    motrice                                             •   Centre d’hébergement Ernest-Brisson
                                                        •   Centre d’hébergement d’Aylmer
                                                        •   Centre d’hébergement de la Vallée-de-la-Lièvre
                                                        •   Centre d’hébergement de Gracefield
                                                        •   Centre d’hébergement de Mansfield-et-Pontefract
                                                        •   MDAA de Maniwaki

Le SOUMISSIONNAIRE s’engage à établir avec les professionnels de Santé Québec Outaouais un plan de mise en
place, de formation, de rodage ainsi que d’installation finale et réaliste.
La livraison de la solution à Santé Québec Outaouais doit se faire en une seule livraison complète par solution et
par installation, sauf entente préalable. L’ADJUDICATAIRE recevra un bon de commande par solution et par
installation.
Un bon de commande est non sujet à autorisation pour paiement final, tant et aussi longtemps que la solution
n’est pas livrée, installée et acceptée par Santé Québec Outaouais. Cela inclut également, s’il y a lieu, tous les
documents relatifs à leur fonctionnement. Ces documents doivent être fournis à Santé Québec Outaouais au dépôt
de la soumission.

Délais d’implantation
Le SOUMISSIONNAIRE devra avoir exécuté les travaux de la première phase pour l’hiver 2027. L’implantation
complète de la solution devrait être faite en deux phases telles que décrites ci-haut et le SOUMISSIONNAIRE devra
prévoir une période de 3 mois maximum entre la phase 1 et 2. Toutefois, il est à noter que la séquence de
déploiement est susceptible d’être réévaluée selon la situation au moment de la planification du déploiement.

Installation et fonctionnement
La SOUMISSION doit inclure tous les coûts associés à l’installation fonctionnelle, comprenant la mise en place, la
mise en marche ainsi que les tests finaux en vue de l’acceptation provisoire (après la période de tests de 30 jours)
de la solution informatique. Le SOUMISSIONNAIRE doit fournir un plan de projet et est tenu de s’y conformer
après accord entre les parties prenantes.
Le SOUMISSIONNAIRE s’engage à fournir et à mettre en place lors de l’implantation les deux environnements
suivants :
    •   Production : Environnement présentant la robustesse requise pour l’utilisation de la PCI, où les données
        réelles sont exploitées, selon les configurations propres à chaque secteur et propres à chaque installation
    •   Test : Environnement où des tests de toute nature peuvent être effectués sans modifier les données de
        production, par exemple pour tester de nouvelles versions ou configurations. Les données sont soit une

Document d’appel d’offres SQO-2627-034-L -                                                                 11
Acquisition d'une solution informatique en prévention et contrôle des infections
Santé Québec Outaouais

        copie des données de production, soit des données fictives, mais distinctes des données de production.
        L’environnement doit aussi refléter les configurations de la production.

Le SOUMISSIONNAIRE s’engage à fournir des tutoriels et tout support pédagogique (documents pertinents, ex. :
guides) pour faciliter l’apprentissage sur l’environnement test et s’engage à fournir tout outil de diagnostic de la
solution.
Le SOUMISSIONNAIRE est tenu de donner à Santé Québec Outaouais tous les documents nécessaires à
l’installation de la solution informatique lors du dépôt de la soumission.

Santé Québec Outaouais s’attend à recevoir les services ci-dessous. La SOUMISSION doit donc refléter et inclure
ces exigences quant à l’installation :
    •   Programmation et configuration des applications en collaboration avec les pilotes des solutions.
    •   Chargement des données :
         o   Les données relatives aux comptes utilisateurs, les gabarits, et toute autre donnée de base requise
             pour la mise en fonction de l’application doivent être chargées.

         o   Le chargement des données historiques des systèmes source comme mentionné dans la grille de
             conformité, ces données doivent être chargées et testées avant les déploiements. Le
             SOUMISSIONNAIRE pourra travailler de concert avec les spécialistes de la DTBI de Santé Québec
             Outaouais pour l’extraction des données à charger.

    •   Recommandation et mise en place des méthodes de sauvegarde et de restauration des données.
    •   Recommandation et mise en place de la méthode de restauration/récupération des applications en cas de
        malfonctionnement.
    •   Directives et procédures quant aux mises à niveau de la portion ordinateurs personnels le cas échéant.

Gestion de projet et implantation
Le SOUMISSIONNAIRE doit inclure les services d’un gestionnaire de projet expérimenté pour le déploiement de la
solution de PCI qui travaillera en collaboration avec le chargé de projet de Santé Québec Outaouais et le pilote
applicatif.

Le SOUMISSIONNAIRE devra inclure une ressource sur place pour assister les utilisateurs au déploiement, pour
une période minimale de 10 jours pour l’ensemble des hôpitaux et 7 jours pour l’ensemble les milieux de vie
(MDAA et centres d’hébergement), pendant les heures d’ouverture (de 8h à 16h30 en semaine), pour les utilisateurs
PCI. La ressource devra être joignable par téléphone et courriel après la période minimale. Ces activités doivent se
retrouver dans le plan de projet et doivent être modulables en fonction des besoins. Cet accompagnement des
utilisateurs au déploiement devra aussi se faire lors de l’implantation des solutions dans toutes les installations de
Santé Québec Outaouais incluses au devis.

Document d’appel d’offres SQO-2627-034-L -                                                                  12
Acquisition d'une solution informatique en prévention et contrôle des infections
Santé Québec Outaouais

Disponibilité des modules, bases de connaissance et thésaurus
Le SOUMISSIONNAIRE s’engage à maintenir et à rendre disponible un inventaire de modules, bases de
connaissance et thésaurus ou de tout produit requis pour maintenir la solution en bon état de fonctionnement
pour une période minimale de 10 ans.

Développements
Advenant un changement des lois, politiques et règlements, L’ADJUDICAIRE s’engage à travailler de concert avec
Santé Québec Outaouais à l’élaboration de la fonctionnalité requise par ce changement. À cette fin, il soumet son
taux horaire pour les services professionnels et techniques au Bordereau de prix pour toute la durée du contrat.

Formation de pilote
LE SOUMISSIONNAIRE doit inclure dans sa SOUMISSION une formation de pilotage du système d’une durée
minimale de 2 jours afin de former au moins 2 pilotes. L’assistance au besoin par le SOUMISSIONNAIRE sur place
ou à distance ainsi que le guide d’utilisateur seront également requis.

Formation des utilisateurs
LE SOUMISSIONNAIRE doit inclure dans sa SOUMISSION un plan de formation destiné au personnel utilisateur du
service de la PCI. Santé Québec Outaouais prévoit former environ 20 utilisateurs dont certains travaillent autant
dans les hôpitaux que dans les milieux de vie. Le plan de formation devra être approuvé par les personnes
mandatées à Santé Québec Outaouais. La formation doit être en français et inclure tout le matériel didactique
(guides et documents) nécessaire. Dans le plan de formation proposé, le SOUMISSIONNAIRE doit tenir compte
des conditions suivantes :
    •   La préparation des formations, les formations et les suivis post-formation doivent être coordonnés avec
        les responsables de ce projet à Santé Québec Outaouais.
    •   Le matériel didactique en français (préférablement avec une solution d’apprentissage électronique « e-
        learning », des affiches ou des feuillets de renseignements, vidéo, etc.) servant aux formations doit être
        fourni par le SOUMISSIONNAIRE et être adapté spécifiquement aux besoins de la formation de
        l’ORGANISME PUBLIC.
    •   Le SOUMISSIONNAIRE doit utiliser ses propres fournitures lors des formations.
    •   Les formations devront se faire sur le quart de travail de jour (8h à 16h), en présentiel ou à distance.
    •   Les principaux points abordés doivent être notamment, mais pas exclusivement : le rappel des bonnes
        pratiques, l’utilisation des solutions ainsi que la présentation et la bonne exploitation des dites solutions
        (incluant le volet rapport statistique le cas échéant).

Formation technique (optionnelle)

Document d’appel d’offres SQO-2627-034-L -                                                                  13
Acquisition d'une solution informatique en prévention et contrôle des infections
Santé Québec Outaouais

Si besoin, une formation technique peut être offerte à 2 membres des équipes des opérations. Cette formation
peut porter sur la maintenance des solutions ainsi que les mesures de sécurité informationnelles qui sont présentes
dans la solution.

Contrat de soutien
(voir annexe 5 - Niveaux de service attendus)

Le SOUMISSIONNAIRE propose un prix pour un contrat de service avec couverture complète pour la solution. Le
contrat de service demandé est d’une durée de 3 ans ferme plus 2 années en option selon les modalités suivantes :

    •   Le contrat de service doit inclure la main-d’œuvre, les déplacements, le support téléphonique, les mises à
        jour et les rehaussements complets des solutions, les entretiens particuliers s’il y a lieu (ex. : amélioration,
        ajout et/ou correction de certaines règles de surveillance) ainsi que les entretiens préventifs au niveau du
        serveur et de la base de données.
    •   Pour la solution de PCI, le SOUMISSIONNAIRE doit assurer une couverture de 8h à 16h30 du lundi au
        vendredi et de 8h à 16h le samedi, dimanche et les jours fériés pour les appels de service pour la durée
        du contrat de service.
    •   Le SOUMISSIONNAIRE doit respecter les niveaux de services tels que décrits à l’annexe 5 du Devis
        technique Niveaux de service.
    •   Le SOUMISSIONNAIRE ne doit pas limiter le nombre d’appels de service.
    •   Le SOUMISSIONNAIRE doit offrir le support téléphonique pour des questions cliniques ou informatiques.
    •   Le service doit être en français.

Contenu minimal à inclure dans la
soumission
Afin de faciliter le traitement et l’analyse des soumissions, le SOUMISSIONNAIRE doit livrer les documents listés
en annexe au Formulaire de soumission. Dans la Grille de conformité à la colonne « Détails », le SOUMISSIONNAIRE
doit préciser le nom du fichier où les informations sont décrites lorsqu’applicable.

Modalités de décaissement
Les paiements relatifs au projet se feront selon des étapes clés par installation et par implantation selon les
modalités suivantes :

Document d’appel d’offres SQO-2627-034-L -                                                                    14
Acquisition d'une solution informatique en prévention et contrôle des infections
Santé Québec Outaouais

                                     Étapes clés                                   Modalité

Adjudication finale et émission du bon de commande                                   15 %

Fin de la phase 1 - Hôpitaux                                                         30 %

Fin de la phase 2 - Milieux de vie                                                   30 %

Acceptation finale                                                                   25 %

Document d’appel d’offres SQO-2627-034-L -                                                  15
Acquisition d'une solution informatique en prévention et contrôle des infections
Santé Québec Outaouais

Annexe 1 – Description de l’environnement
technologique de Santé Québec Outaouais

              Service                                               Description
                                    TCP/IP de type LAN avec couche Mutlti-site Layer3 – 100/1000 Mbps Base-t
Réseau                              Ethernet avec SSL et du QoS (qualité de service)
                                    L’accès à Internet est géré et sécurisé par le RITM qui est le réseau de
Internet                            télécommunication provincial pour les ministères et organismes
                                    gouvernementaux

Wif1                                Réseau privé interne répondant à la norme IEEE 802.1x avec sécurité WPA2.

                                    Le soutien distance se fait vers les serveurs applicatifs avec des comptes
Soutien à distance                  fournisseurs

Gestion de systèmes Windows         SCCM

                                    Active Directory     avec   LDAP     (intégration   des   applications     pour
Contrôle d’accès et autorisation    authentification)

Navigateur Internet                 Microsoft Edge ou Chrome

Système de Messagerie               Outlook (Microsoft Office 365 Outlook – solution provinciale)

Antivirus                           Windows Defender pour serveurs et postes de travail

Environnement de sauvegarde si      Pour les serveurs, chaque jour chaque semaine chaque mois chaque 3-6-12
solution infonuagique n’est pas     mois il y a des sauvegardes qui se font il y en a qui sont envoyés sur cassette
disponible                          au besoin c’est avec l’outil Networker. Ceux qui ne sont pas envoyés sur tape
                                    restent sur le datadomain un mois puis sont effacés.

Système d’exploitation Serveur      Minimalement Windows Serveur 2022 et plus – 64 Bits

Centre de données                   Infrastructure de type Hyperconvergée

Hyperviseur                         Vmware vsphere, Nutanix Acropolis

Document d’appel d’offres SQO-2627-034-L -                                                                16
Acquisition d'une solution informatique en prévention et contrôle des infections
Santé Québec Outaouais

Système d’exploitation              Windows 11
Poste Client

Application                         Toutes les applications doivent être compatibles avec Windows 11.

                                        •   Pas de client léger
                                        •   Ordinateurs de table
Postes de travail                       •   Portables
                                        •   Téléphones         intelligents     (iOS         ou        Androïde)
                                            Tablettes électroniques (iOS ou Androïde)
                                    Un téléchargement des rustines et correctifs de sécurité du système
                                    d’exploitation effectuée régulièrement sur tous les ordinateurs et serveurs de
Mise à jour Windows                 Santé Québec Outaouais à partir d’un serveur transitoire qui propage sur les
                                    autres postes. Un SCCM est envisagé pour des mises à jour automatiques.
                                        •   Microsoft Office 2016.
Suite bureautique
                                        •   MS Office 365 pour des exceptions bien définies.
                                        •   Pour les ordinateurs de table : 24 pouces et plus
                                        •   Tablettes électroniques :10 pouces et plus
Moniteurs
                                        •   Ordinateurs portables : 13 pouces et plus
                                        •   Téléphones intelligents : selon modèle
                                        •   Tous les accès au réseau et aux postes informatiques sont contrôlés
                                            par des Active directory
Droits d’accès                          •   Stratégies de groupe de sécurité.
                                        •   Aucun accès administrateur sur les postes

Document d’appel d’offres SQO-2627-034-L -                                                               17
Acquisition d'une solution informatique en prévention et contrôle des infections
Santé Québec Outaouais

Annexe 2 - Schéma d’architecture de Santé
Québec Outaouais

Document d’appel d’offres SQO-2627-034-L -                                         18
Acquisition d'une solution informatique en prévention et contrôle des infections
Santé Québec Outaouais

Annexe 3 - Schéma des interfaces (DTBI)

Document d’appel d’offres SQO-2627-034-L -                                         19
Acquisition d'une solution informatique en prévention et contrôle des infections
Santé Québec Outaouais

Annexe 4 - Spécifications des systèmes
interfacés (DTBI)
          Système d’information                     Fournisseur          Version   Données à    Volume
                                                                                    charger

eClinibase (eRDV)                              LGI Solutions Santé     9.21.1      Oui

Clinibase CI (Index- ADT - hôpitaux)           LGI Solutions Santé     5.0.0.2     Oui         2 ans

Clinibase (Index- ADT - MDAA)                  LGI Solutions Santé     5.4         Oui

SICHELD (Index-ADT – volet CHSLD)              LGI Solutions Santé     5.4         Oui

GESPHARx8                                      CGSI                    8.4.2       Non

RADIMAGE                                       LGI Solutions Santé     3.3         Non

Medurge                                        LGI Solutions Santé     2.4.3001    Non

GIC                                            CHU Québec              12.5.0.1    Oui

SIL-P (labos)                                  Médisolution            4.5.8.4.6   Oui

Document d’appel d’offres SQO-2627-034-L -                                                        20
Acquisition d'une solution informatique en prévention et contrôle des infections
Santé Québec Outaouais

Annexe 5 – Niveaux de services attendus
                                              Niveau de services

      Priorité     Prise en charge     Cibles de résolution               Critères de catégorisation

 P1                                                            Utilisateur ou groupe d’utilisateurs éprouvent un
                  4h                   1 jour ouvrable         problème qui empêche d’utiliser l’application et il
 Haute                                                         n’y a pas de solution de contournement.

                                                               Un utilisateur ou un groupe d’utilisateurs
 P2                                                            éprouve un problème, mais ils peuvent utiliser
                  1 jour ouvrable      2 jours ouvrables
 Moyenne                                                       l’application ou il y a une solution de
                                                               contournement.

 P3                                                            Un seul utilisateur éprouve un problème localisé
                  2 jours ouvrables    4 jours ouvrables       lors de l’utilisation de l’application et il y a une
 Basse
                                                               solution de contournement.

 P4 Information   5 jours ouvrables    10 jours ouvrables      Utilisateur ou groupe d’utilisateurs demande de
                                                               l’information ou émet un commentaire.

Document d’appel d’offres SQO-2627-034-L -                                                                  21
Acquisition d'une solution informatique en prévention et contrôle des infections
Santé Québec Outaouais

Annexe 6 – Glossaire
 ADT              Admission, départ, transfert

 BD               Base de données

 BGNMR            Bacille à gram négatif multirésistantes

 BGNPC            Bacille à gram négatif productrice de carbapenemase

 BLSE             Bactérie productrice de bêta-lactamase a spectre étendu

 BMR              Bactéries multirésistantes

 C. diff.         Clostridium difficile

 CHSLD            Centre d'hébergement de soins de longue durée

 Clinibase        Système d’admission Index Patient/ADT volet MDAA

 Clinibase CI     Système d’admission Index Patient/ADT volet hôpitaux

 COVID-19         SARS-CoV-2 maladie a coronavirus

 DACD             Diarrhée associée au C. diff.

 PC               Ordinateur personnel

 DTBI             Direction des technologiques biomédicales et de l’information

 eClinibase       Système clinico-administratif permettant de gérer les rendez-vous, les notes professionnelles

 EPC              Entérobactérie productrice de carbapénémase

 ERDV             eRendez-vous

 ERV              Entérocoques résistants à la Vancomycine

 GIC              Système de gestion des interventions chirurgicales (bloc opératoire)

 INSPQ            Institut National de Santé Public du Québec

 LSSSS            Loi sur les services de santé et les services sociaux

 MCN              Ministère de la cybersécurité et du numérique

 MDAA             Maison des aînés et alternatives

 MedUrge          Système d’information pour les urgences (tous les hôpitaux)

 MSSS             Ministère de la Santé et des Services sociaux

Document d’appel d’offres SQO-2627-034-L -                                                               22
Acquisition d'une solution informatique en prévention et contrôle des infections
Santé Québec Outaouais

 PAV              Pneumonie associée au ventilateur

 PCI              Prévention et contrôle des infections

 Radimage         Système de gestion des données en imagerie médicale

 RITM             Réseau intégré de télécommunications multimédia

 Renal insight    Système d’information en néphrologie (hémodialyse)

 RTSS              Réseau de télécommunications sociosanitaire

 SARM             Staphylococcus aureus résistant à la méthicilline

 SICHELD          Système d’information clientèle en centre d’hébergement et de soins de longue durée

 SIL-P            Système d’information de laboratoire provincial

 SI               Système d’information

 SI-SPIN          Système informatique de surveillance provinciale des infections nosocomiales

 TI               Technologie de l’information

 TS               Terminal server

 VDI              Virtual Desktop Infrastructure

Document d’appel d’offres SQO-2627-034-L -                                                          23
Acquisition d'une solution informatique en prévention et contrôle des infections
Santé Québec Outaouais
```
