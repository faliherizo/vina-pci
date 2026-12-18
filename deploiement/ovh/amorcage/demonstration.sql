-- ST-64 (ADR 0058) : amorçage de la démonstration sur un palier OVH, après les migrations (contexte Liquibase « demo »).
-- Exécuté à chaque déploiement OVH, après la bascule ; sans le contexte « demo », le tenant fictif n'existe pas et rien ne change.
-- Idempotent : rejoué à chaque déploiement, il ne fait que rétablir le même état. Données FICTIVES uniquement.
-- La variable psql « domaine » (validée par preparer-le-palier.sh) forme l'émetteur ; :'domaine' la cite comme littéral SQL.
\set ON_ERROR_STOP on
\set emetteur 'https://' :domaine '/oidc/realms/pci-demo'

BEGIN;

-- Fournisseur d'identité du tenant « demo » (MT-12 a, ADR 0036) : son royaume Keycloak, joint par l'adresse publique (la garde
-- SSRF refuse toute adresse interne). Visible au choix de l'organisation sur la page de connexion (MT-12 b).
SELECT set_config('app.portee', 'plateforme', true) AS portee \gset
UPDATE locataire.locataire
SET fournisseur_identite = jsonb_build_object(
        'emetteur', :'emetteur',
        'adresseCles', :'emetteur' || '/protocol/openid-connect/certs',
        'clientId', 'pci-web',
        'audience', 'pci-api',
        'etendue', 'profile',
        'revendicationSujet', 'sub',
        'estActif', true,
        'estVisibleAuChoix', true),
    modifie_le = now()
WHERE code = 'demo'
  AND fournisseur_identite IS DISTINCT FROM jsonb_build_object(
        'emetteur', :'emetteur',
        'adresseCles', :'emetteur' || '/protocol/openid-connect/certs',
        'clientId', 'pci-web',
        'audience', 'pci-api',
        'etendue', 'profile',
        'revendicationSujet', 'sub',
        'estActif', true,
        'estVisibleAuChoix', true);

-- Rattachement du compte « administratrice-demo » du royaume à l'utilisateur fictif « developpeur-local » (identite/demo.sql),
-- titulaire du rôle d'administration complet du tenant. Sujet externe = « sub », identifiant immuable fixé dans le royaume
-- (keycloak/pci-demo-realm.json) : jamais « preferred_username », qui peut changer de titulaire (MT-12, règle 6).
SELECT set_config('app.locataire_id', '0f3c2b1a-0000-4000-8000-00000000d3a0', true) AS locataire \gset
INSERT INTO identite.identite_externe (locataire_id, id, utilisateur_id, emetteur, sujet_externe)
SELECT u.locataire_id, md5(u.locataire_id::text || 'identite-externe-administratrice-demo')::uuid, u.id, :'emetteur',
       '5c1f0e10-0000-4000-8000-0000000064a3'
FROM identite.utilisateur u
WHERE u.locataire_id = '0f3c2b1a-0000-4000-8000-00000000d3a0' AND u.sujet = 'developpeur-local'
ON CONFLICT (locataire_id, id) DO UPDATE SET emetteur = EXCLUDED.emetteur, sujet_externe = EXCLUDED.sujet_externe;

-- Rattachement des comptes des profils métier (ST-67) à leurs utilisateurs fictifs (identite/demo.sql, demo-030), même règle.
INSERT INTO identite.identite_externe (locataire_id, id, utilisateur_id, emetteur, sujet_externe)
SELECT u.locataire_id, md5(u.locataire_id::text || 'identite-externe-' || c.sujet)::uuid, u.id, :'emetteur', c.sub
FROM (VALUES ('conseillere-demo', '5c1f0e10-0000-4000-8000-0000000067c1'),
             ('gestionnaire-demo', '5c1f0e10-0000-4000-8000-0000000067c2'),
             ('pilote-demo', '5c1f0e10-0000-4000-8000-0000000067c3'),
             ('microbiologiste-demo', '5c1f0e10-0000-4000-8000-0000000067c4'),
             ('superutilisateur-demo', '5c1f0e10-0000-4000-8000-0000000067c5'),
             ('ti-demo', '5c1f0e10-0000-4000-8000-0000000067c6')) AS c(sujet, sub)
JOIN identite.utilisateur u ON u.locataire_id = '0f3c2b1a-0000-4000-8000-00000000d3a0' AND u.sujet = c.sujet
ON CONFLICT (locataire_id, id) DO UPDATE SET emetteur = EXCLUDED.emetteur, sujet_externe = EXCLUDED.sujet_externe;

-- Comptes du comité d'évaluation de l'appel d'offres SQO-2627-034-L (identite/demo.sql, demo-035) : un compte neuf par évaluateur,
-- chacun enrôlant son propre second facteur à la première connexion (ADR 0065), rôle d'administration complet du tenant fictif.
INSERT INTO identite.identite_externe (locataire_id, id, utilisateur_id, emetteur, sujet_externe)
SELECT u.locataire_id, md5(u.locataire_id::text || 'identite-externe-' || c.sujet)::uuid, u.id, :'emetteur', c.sub
FROM (VALUES ('evaluation-a-demo', '5c1f0e10-0000-4000-8000-0000000067d1'),
             ('evaluation-b-demo', '5c1f0e10-0000-4000-8000-0000000067d2'),
             ('evaluation-c-demo', '5c1f0e10-0000-4000-8000-0000000067d3')) AS c(sujet, sub)
JOIN identite.utilisateur u ON u.locataire_id = '0f3c2b1a-0000-4000-8000-00000000d3a0' AND u.sujet = c.sujet
ON CONFLICT (locataire_id, id) DO UPDATE SET emetteur = EXCLUDED.emetteur, sujet_externe = EXCLUDED.sujet_externe;

COMMIT;
