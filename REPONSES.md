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