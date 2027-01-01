# Backend STRATECH

Java 25, Spring Boot 4.1. Configurer DB_URL, DB_USERNAME et DB_PASSWORD pour PostgreSQL, puis lancer `mvn spring-boot:run`. Définir ADMIN_EMAIL et ADMIN_PASSWORD pour créer le premier compte puis retirer ces variables. Utiliser HTTPS en production.

Les en-têtes Forwarded sont ignorés par défaut. Derrière un proxy, activer FORWARD_HEADERS_STRATEGY=framework uniquement si le proxy remplace les en-têtes fournis par le client et que le backend est inaccessible directement. Sinon, la limitation par IP peut regrouper les visiteurs du proxy.

## Organisation

Un paquet par couche sous `com.stratech.site` :

```
domain          toutes les entités JPA
domain.enums    rôles, statuts et autres énumérations
repository      tous les accès à la base de données
service         règles métier, transactions et e-mails
dto             données reçues et renvoyées par l'API
web             contrôleurs REST
security        compte connecté et limitation des essais
config          sécurité, web et propriétés
exception       erreurs métier et leur traduction en réponses HTTP
util            fonctions partagées
```

Un contrôleur appelle un service, et un service appelle les repositories. Les contrôleurs n'échangent que des DTO, jamais des entités. Les contrôleurs d'administration commencent par `Admin` et répondent sous `/api/v1/admin`.

## API

| Accès | Adresses sous `/api/v1` |
|---|---|
| Public | `GET /site`, `/categories`, `/products`, `/products/{slug}`, `/pages/{slug}`, `POST /quotes` |
| Connexion | `POST /auth/login`, `GET /auth/me`, `POST /auth/logout` |
| Administrateur, éditeur | `/admin/products`, `/admin/categories`, `/admin/pages`, `/admin/media` |
| Administrateur, commercial | `/admin/quotes` |
| Administrateur | `/admin/settings`, `/admin/users` |
| Tout compte connecté | `/admin/dashboard` |

Les erreurs suivent la RFC 9457 : `detail` contient une phrase affichable et `errors` le message de chaque champ.

## Sécurité

La session est un cookie `HttpOnly`, protégé par un jeton CSRF que le frontend renvoie dans `X-XSRF-TOKEN`. Le frontend et l'API doivent donc partager la même origine : proxy Angular en développement, nginx en production.

## Base de données

Flyway applique `db/migration` au démarrage. Ne modifiez jamais une migration déjà exécutée en ligne : ajoutez un fichier `V3__...sql`. `db/demo` n'est chargé qu'avec le profil `dev`.
