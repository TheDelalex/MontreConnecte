# A propos du projet
Cette application Java simule l'affichage et le comportement d'une montre connecté

# Comment lancer l'application ?
A la racine du projet :  
Compilation :`javac -d out src\config\*.java src\ecran\*.java src\ecran\rendu\*.java src\main\*.java src\montre\*.java src\ui\*.java`  
Execution : `java -cp out _Main.Main`

Un dossier out sera créé, puis une compilation des fichiers sera faite.

# Comment lire le projet ?
Le projet suit une structure simple : un découpage en 5 dossiers  
src/config --> Gère la sauvegarde des paramètres de la montre  
src/ecran --> Gère les différents écrans. C'est notamment ici que devra être ajouté d'autre écran  
src/ecran/rendu --> Contient les différents manières d'afficher l'heure au sein de la montre  
src/montre --> Classes gérant la logique de la montre, sa forme et son fond  
src/ui --> Ici est crée la fenetre principal et l'affichage de la montre.

Chaque écran gère sa logique et son affichage : elle sait se dessiner et se gérer

# J'aimerais ajouter un écran de météo sur la montre, comment faire ?
Il suffit de créer une classe pour votre écran : vous pouvez découper votre écran
en plusieurs classes, tant qu'une des classes implémente l'interface Ecran et est ajouté à la montre
via la méthode ajouterEcran() de la classe Montre dans le Main.
Si votre écran doit se mettre à jour souvant (Comme pour un chronomètre par exemple), il est important 
d'implémenter aussi l'interface RepaintAware.
