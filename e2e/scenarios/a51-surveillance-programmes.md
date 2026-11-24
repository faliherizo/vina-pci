# A.1.2 et A.5 — Programmes SI-SPIN, résultat textuel, résultat non conforme, nouveau pathogène

**Exigences.** A.1.2.4 (SARM), A.1.2.5 (ERV), A.1.2.6 (BGNPC), A.1.2.9 (BGNMR), A.1.2.8 (COVID-19 reçu en texte), A.5.1 (seul un
résultat conforme à l'algorithme crée un cas), A.1.6 et A.6.2 (un nouveau pathogène est surveillé dès sa définition publiée, sans
redéploiement) ; EF-002, EF-019.
**Spécification** `e2e/tests/a51-surveillance-programmes.spec.ts` · **données** `e2e/donnees/a51-surveillance-programmes.json`.

```gherkin
# language: fr
Fonctionnalité: Surveillance automatisée de chaque programme

  Contexte:
    Étant donné les catalogues du laboratoire et des programmes du tenant, avec les codes du système source
    Et un patient fictif admis il y a 6 jours dans une installation dédiée

  Plan du Scénario: Un résultat conforme fait naître un cas candidat du programme
    Étant donné une définition du programme « <programme> » (organisme « <organisme> », spécimen « <specimen> », 48 heures)
      rédigée par l'administratrice et publiée par l'approbateur
    Lorsque le laboratoire transmet un résultat « <observation> » de valeur « <valeur source> » prélevé 72 heures après l'admission
    Alors la fiche du patient présente un cas candidat du programme, et l’API un cas de cette définition

    Exemples:
      | programme | organisme  | specimen    | observation         | valeur source |
      | SARM      | SARM       | ECOUV-NASAL | 11475-1 (codé, CWE) | MRSA          |
      | ERV       | ERV        | SELLES      | 11475-1 (codé, CWE) | VRE           |
      | BGNPC     | BGNPC      | SELLES      | 11475-1 (codé, CWE) | CPE           |
      | BGNMR     | BGNMR      | URINE       | 11475-1 (codé, CWE) | MDRGN         |
      | COVID19   | SARS-COV-2 | NASOPHARYNX | 94500-6 (texte, ST) | DETECTE       |

  Scénario: Un résultat d'un autre organisme ne crée aucun cas (A.5.1)
    Étant donné la définition du programme « SARM » publiée
    Lorsque le laboratoire transmet, pour le même spécimen, un résultat « VRE »
    Alors aucun cas de cette définition n’est créé, et la fiche annonce « Aucun cas pour ce patient. »

  Scénario: Un pathogène émergent est surveillé dès sa définition publiée (A.1.6, A.6.2)
    Étant donné le programme « Candida auris » ajouté au catalogue des programmes pendant l'exploitation
    Et sa définition publiée
    Lorsque le laboratoire transmet un résultat « CAUR » sur une plaie
    Alors la fiche du patient présente un cas candidat du nouveau programme, sans redéploiement
```
