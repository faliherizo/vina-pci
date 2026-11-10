# Diagrammes d'architecture

## 1. Contexte système (C4 — niveau 1)
```mermaid
flowchart LR
  PCI[Conseillères / gestionnaire PCI]
  PIL[Pilote / super-utilisateur]
  MICRO[Microbiologiste]
  DTBI[DTBI / équipes TI]
  SYS((Plateforme régionale PCI))
  ADT[Clinibase CI / Clinibase / SICHELD]
  LAB[SIL-P]
  IMG[Radimage]
  RDV[eClinibase / ERDV]
  BUS[ESV2]
  SPIN[SI-SPIN / INSPQ]
  PCI --> SYS
  PIL --> SYS
  MICRO --> SYS
  DTBI <--> SYS
  ADT --> BUS --> SYS
  LAB --> BUS
  IMG --> BUS
  RDV --> BUS
  SYS <--> BUS
  SYS <--> SPIN
```

## 2. Conteneurs (C4 — niveau 2)
```mermaid
flowchart TB
  subgraph Client
    WEB[Portail Web responsive]
  end
  subgraph Plateforme PCI
    GW[API Gateway / BFF]
    IAM[Identité et autorisation]
    CASE[Services de cas et surveillance]
    OUT[Isolements / transferts / éclosions]
    RULE[Moteur de règles PCI]
    REPORT[Reporting / exports]
    INT[Services d'intégration]
    MQ[Broker / files de messages]
    DB[(Base transactionnelle)]
    DWH[(Zone analytique)]
    AUD[Audit / observabilité]
  end
  WEB --> GW
  GW --> IAM
  GW --> CASE
  GW --> OUT
  GW --> REPORT
  CASE --> RULE
  CASE --> DB
  OUT --> DB
  INT <--> MQ
  MQ --> CASE
  REPORT --> DWH
  DB --> DWH
  GW --> AUD
  INT --> AUD
  RULE --> AUD
```

## 3. Déploiement (conceptuel)
```mermaid
flowchart TB
  subgraph Zone institutionnelle
    USER[Postes Windows 11 / Edge / Chrome / appareils mobiles]
    RITM[RITM / accès réseau approuvé]
  end
  subgraph Zone applicative sécurisée
    WAF[WAF / reverse proxy]
    APP[Services applicatifs redondés]
    WORK[Workers d'intégration]
    QUEUE[(Files de messages)]
  end
  subgraph Zone données
    DB[(Base de données chiffrée)]
    BACKUP[(Sauvegardes immuables)]
    LOG[(Journaux centralisés)]
  end
  EXT[ESV2 / systèmes sources / SI-SPIN]
  USER --> RITM --> WAF --> APP
  EXT <--> WORK
  WORK <--> QUEUE
  APP --> DB
  DB --> BACKUP
  APP --> LOG
  WORK --> LOG
```

## 4. Séparation des environnements
```mermaid
flowchart LR
  DEV[Développement] --> CI[Pipeline CI/CD + contrôles]
  CI --> TEST[Environnement de test]
  TEST --> UAT[Validation métier / PCI et DTBI]
  UAT --> PROD[Production]
  PROD --> MON[Supervision]
  PROD --> BCK[Sauvegarde / restauration]
```

## Multi-tenant et paramétrage

Les règles transverses (isolation par tenant, aucune référence fonctionnelle figée, administration par tenant, critères d'acceptation MT-CA-1 à MT-CA-8) sont définies **une seule fois** dans [`07_architecture_multitenant_parametrage.md`](07_architecture_multitenant_parametrage.md). Ce document s'y conforme et ne les répète pas.
