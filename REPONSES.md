# Réponses - TP JDBC IsepCash

## Partie 1

**1. À quoi servent groupId, artifactId et version ?**
- groupId : identifie l'organisation ou le groupe du projet (sn.isep.dbe).
- artifactId : le nom du projet ou de la bibliothèque (isepcash-jdbc).
- version : la version du projet (1.0-SNAPSHOT, SNAPSHOT signifie en cours de développement).

Ensemble, ils identifient le projet dans Maven.

**2. Où Maven a-t-il rangé le pilote ?**
C:\Users\Utilisateur\.m2\repository\com\mysql\mysql-connector-j\9.1.0\mysql-connector-j-9.1.0.jar

**3. Quelle dépendance apparaît sans que je l'aie écrite ? Pourquoi ?**
protobuf-java 4.261.. C'est une dépendance transitive : le pilote MySQL en a besoin, donc Maven l'ajoute automatiquement.

**4. Que contient le dossier target ? Pourquoi ne pas le pousser ?**
Il contient les fichiers générés par Maven, dont les classes compilées (par exemple Main.class dans target/classes).
On ne le pousse pas sur GitHub car Maven peut le recréer à partir du code source avec mvn compile. Il alourdirait le dépôt inutilement.

## Partie 2

**5. Message de l'exception avec un mauvais mot de passe**
java.sql.SQLException: Access denied for user 'isep'@'localhost' (using password: YES)

**6. Que se passe-t-il sans la dépendance mysql-connector-j ?**
java.sql.SQLException: No suitable driver found for jdbc:mysql://localhost:3306/isepcash?allowPublicKeyRetrieval=true&useSSL=false

La compilation réussit car le code utilise seulement les classes java.sql fournies avec Java. L'erreur arrive à l'exécution : DriverManager ne trouve aucun pilote capable de gérer l'adresse jdbc:mysql.

**7. Pourquoi ne jamais pousser un vrai mot de passe sur GitHub ?**
Les personnes qui ont accès au dépôt peuvent le lire (tout le monde si le dépôt est public) et s'en servir pour accéder à la base. Même supprimé ensuite, il reste dans l'historique Git. S'il a été poussé, il faut le changer.

## Partie 3
**8. Pourquoi commencer par DROP TABLE IF EXISTS ?**
Pour supprimer l'ancienne table si elle existe, et repartir d'une table vide à chaque lancement. Sans cette ligne, au deuxième lancement, le CREATE TABLE échoue : MySQL répond que la table 'compte' existe déjà. IF EXISTS évite aussi une erreur quand la table n'existe pas encore (premier lancement).

**9. Pourquoi colonnes() utilise executeQuery et pas executeUpdate ?**
Parce que SHOW COLUMNS renvoie des lignes à lire, donc un ResultSet. executeUpdate sert aux requêtes qui modifient (CREATE, ALTER, DROP, INSERT, UPDATE, DELETE) et renvoie seulement un nombre de lignes touchées, pas des lignes de résultat.

## Partie 4

**10. Que se passe-t-il pour le doublon ?**
L'insertion échoue avec une exception SQL (nom exact à compléter après vérification). Message de MySQL : Duplicate entry '771234567' for key 'PRIMARY'. Le numéro est la clé primaire, donc il doit être unique.

**11. Que se passe-t-il avec Ndeye N'Diaye ? Pourquoi ?**
java.sql.SQLSyntaxErrorException : You have an error in your SQL syntax ... near 'Diaye', 'STD', 0)'.
L'apostrophe de N'Diaye ferme la valeur texte trop tôt dans la requête construite par concaténation. MySQL lit la suite (Diaye') comme du SQL invalide. Ce problème sera réglé avec les requêtes préparées (PreparedStatement), qui séparent la requête des valeurs.

## Partie 5

**12. Que se passe-t-il si on appelle rs.getString("numero") sans avoir appelé rs.next() ?**
java.sql.SQLException: Illegal operation on empty result set.
Le curseur du ResultSet est placé avant la première ligne : il n'y a pas encore de ligne courante à lire. Il faut appeler rs.next() pour se placer sur la première ligne.

**13. Dans trouver, pourquoi un if (rs.next()) suffit-il, sans while ?**
Le numéro est la clé primaire, donc la requête renvoie au plus une ligne. Un seul appel à rs.next() suffit : s'il renvoie true, on lit la ligne, sinon le compte n'existe pas et on renvoie null. Un while ferait une boucle qui ne tournerait qu'une fois au maximum.

**14. Pourquoi faire la somme en SQL (SUM) plutôt que de charger tous les comptes en Java et de les additionner ?**
Le serveur de base de données calcule la somme et renvoie une seule ligne, au lieu d'envoyer tous les comptes sur le réseau vers Java. C'est plus rapide, cela utilise moins de mémoire et de réseau, et c'est plus simple quand il y a beaucoup de comptes.

## Partie 6

**15. Pourquoi écrire solde = solde + 50000 plutôt que de lire le solde en Java, d'ajouter, puis d'écrire le résultat ?**
Le calcul est fait directement par le serveur, en une seule requête : il n'y a pas de SELECT puis UPDATE. Si deux dépôts arrivent en même temps, la méthode lire puis écrire peut perdre l'un des dépôts (les deux lisent le même ancien solde). Avec solde = solde + 50000, le serveur applique chaque addition sur la valeur la plus récente.

**16. Qu'aurait fait bonusParType si on avait oublié le WHERE ? Comment l'aurait-on remarqué dans la valeur renvoyée ?**
Le UPDATE aurait modifié toutes les lignes de la table : les 5 comptes auraient reçu le bonus de 1000, quel que soit leur type. On l'aurait remarqué avec la valeur renvoyée : 5 lignes modifiées au lieu de 2.

## Partie 7

**17. Quelle différence entre DELETE FROM compte, TRUNCATE TABLE compte et DROP TABLE compte ?**
- DELETE FROM compte supprime des lignes (toutes si pas de WHERE, ou seulement celles du WHERE). La table et sa structure restent. On peut cibler des lignes précises.
- TRUNCATE TABLE compte vide toute la table d'un coup, sans WHERE. La structure reste, mais c'est une opération de définition de la table qu'on ne peut généralement pas annuler.
- DROP TABLE compte supprime la table elle-même : la structure et toutes les données disparaissent.

**18. Avant de lancer un DELETE avec un WHERE compliqué, quelle requête prudente exécutez-vous d'abord dans le client mysql ?**
Un SELECT avec exactement le même WHERE (par exemple SELECT * FROM compte WHERE solde = 0, ou SELECT COUNT(*) ...) pour voir quelles lignes seraient supprimées et combien. On lance le DELETE seulement si le résultat correspond à ce qu'on attend.

## Partie 8

**19. Les comptes existaient avant l'ajout de ville. Pourquoi ont-ils tous la valeur Dakar ? Et pourquoi courriel vaut-il null ?**
La colonne ville a été créée avec NOT NULL DEFAULT 'Dakar' : quand on ajoute une colonne, MySQL remplit les lignes existantes avec la valeur par défaut, ici Dakar. La colonne courriel (email) a été créée sans NOT NULL ni DEFAULT : sa valeur par défaut est NULL, c'est-à-dire "pas de valeur", donc les comptes existants ont null.

**20. Que répond MySQL à MODIFY COLUMN titulaire VARCHAR(5) NOT NULL ? Pourquoi est-ce une protection utile ?**
(à compléter avec le message de l'exception observée)
MySQL refuse de réduire la colonne car certains titulaires (par exemple Ibrahima Ndiaye) sont plus longs que 5 caractères. C'est une protection utile : elle évite de tronquer ou de perdre des données déjà enregistrées.

**21. Après la suppression de courriel, lister() fonctionne toujours. Pourquoi ? Quelle partie du code casserait si on supprimait la colonne solde ?**
lister() utilise selectionner(), qui lit les colonnes par leur nom (numero, titulaire, type, solde). Le code Java ne lit jamais courriel, donc sa suppression ne change rien. Si on supprimait solde, rs.getLong("solde") dans selectionner() et trouver() échouerait (colonne introuvable), et aussi deposer, bonusParType, supprimerSoldesNuls, soldeAuMoins, statistiquesParType et ajouter, qui utilisent solde dans leurs requêtes.