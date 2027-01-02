# ADR 001 — Architecture du contrôle d'accès et de l'authentification

* **Statut** : Accepté
* **Date** : 2 janvier 2027
* **Auteur** : Membre A (@jsne-collab) — Sécurité, Comptes et Portail Client

## 1. Contexte et exigences
La plateforme PILOTE gère des projets internes pour NUMERIA SARL ainsi qu'un portail client. Le contrôle d'accès doit répondre à des règles strictes :
1. **Trois rôles globaux** (DIRECTION, COLLABORATEUR, CLIENT) et **trois rôles par projet** (CHEF_DE_PROJET, MEMBRE, OBSERVATEUR), un même collaborateur pouvant avoir des rôles différents selon le projet.
2. **Révocation immédiate** : un utilisateur désactivé (actif = false) doit voir ses requêtes refusées immédiatement, même si son jeton JWT n'a pas encore expiré (durée max 1 heure).
3. **Changement de mot de passe obligatoire** : lors de la première connexion (mustChangePassword = true), toutes les routes métier sont bloquées tant que le mot de passe provisoire n'est pas remplacé via POST /api/v1/auth/password.
4. **Isolation des ressources** : un collaborateur non-membre d'un projet ou un contact client d'une autre organisation reçoit 403 Forbidden sur toute ressource du projet, même s'il devine son identifiant.

## 2. Décision d'architecture
Nous avons retenu une architecture de sécurité **hybride (Stateless JWT + vérification d'état en base)** en deux couches :

### Couche 1 : Authentification JWT et contrôle d'état global (SecurityConfig & JwtAuthenticationConverter)
* **Jeton signé HMAC-SHA256** d'une durée maximale d'une heure (3600 s), transmis dans l'en-tête Authorization: Bearer <token>.
* **Rechargement de l'utilisateur à chaque requête** : le JwtAuthenticationConverter interroge UtilisateurRepository à partir du subject du jeton :
  * Si actif == false, une DisabledException est levée (401 Unauthorized), garantissant la révocation instantanée sans liste noire de jetons.
  * Si doitChangerMotDePasse == true, l'autorité PASSWORD_CHANGE_REQUIRED est injectée dynamiquement, restreignant l'accès aux seules routes POST /api/v1/auth/password et GET /api/v1/me.

### Couche 2 : Contrôle d'accès granulaire par projet (@PreAuthorize + bean AccesProjet)
* Un composant transversal unique (@Component("accesProjet")) centralise les règles d'accès aux projets (peutConsulterProjet, estChefOuDirection, peutModifierProjet).
* Il est invoqué directement sur les méthodes des contrôleurs via @PreAuthorize("@accesProjet.peutConsulterProjet(authentication, #code)"), évitant toute duplication de code de sécurité dans les services métier des modules S2, S3, S4 et S5.

## 3. Alternatives envisagées et rejetées
* **Tout stocker dans les claims du JWT sans accès base** : rejeté, car un utilisateur désactivé par la direction resterait actif jusqu'à l'expiration de son jeton (violation de la règle de sécurité 5.2).
* **Sessions HTTP stateful côté serveur** : rejeté, car moins adapté à une SPA Angular découplée et au contrat REST /api/v1.

## 4. Conséquences
* **Positives** : Révocation immédiate des comptes désactivés, prise en compte instantanée du changement de mot de passe provisoire, code de sécurité centralisé et testable unitairement.
* **Négatives (maîtrisées)** : Une requête légère SELECT sur la table utilisateur est exécutée à chaque appel authentifié (indexée sur la colonne unique username, coût négligeable).
