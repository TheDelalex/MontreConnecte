# Application Java simulant l'écran d'une montré connecté.

## Comment lancer l'application ?
mkdir -p out
javac -d out -sourcepath src src/_Main/Main.java
java -cp out _Main.Main

Un dossier out sera crée, puis une compilation des fichiers sera faite (-sourcepath indique au compilateur
où se trouve les fichiers).
Il résoudra les compilations seul à partir de Main.java

## Comment lire le projet ?
Le projet suit une structure en MVC : Modèle - Vue - Controleur
Le modèle gère la partie logique, sans jamais effectuer de graphique alors que la vue s'occupera de toute la partie
graphique sans jamais faire de logique.
Le controleur quant à lui s'occupe d'effectuer la connexion entre le modèle et la vue.
Le projet est donc découper en 3 packages majeur : Modèle, Vue et Controleur.
### - Modele
#### -- Ecran
Contient tout les 'écran' de la montre, c'est-à-dire ces fonctionnalités (Heure, chronomètre, etc...).
Ils implementent tous l'interface MontreEcran.
#### -- Montre
Contient les caractéristiques de la montre (sa forme, son fond, etc...)
### - Vue
MainWindows gère la fenetre principal qui stockera l'affichage de la montre, ainsi, MontrePanel gère l'affichage de
la montre en fonction de sa couleur ou sa forme.
#### -- Ecran
Contient les vues des différents écran
Ils implementent tous l'interface EcranPanel
### - Controleur
Crée le lien entre les vues et leurs modèles
De même, ils implementent tous EcranControleur
#### -- _Main
Contient le fichier Main.java qui execute le programme.

## J'aimerais ajouter un écran de météo sur la montre, comment faire ?
Il suffit de crée son modèle (sa logique), sa vue (son affichage), son controleur (son lien entre la logique et
l'affichage) et enfin d'instancier tout ça correctement dans le main

Il est obligatoire d'associer vos fichiers au interface correspondante :
1. Modèle : MontreEcran
2. Vue : EcranPanel
3. Controleur : EcranControleur

Et enfin, dans le main :
1. Instancié votre modèle et l'ajouter à la liste des écrans de la montre.
2. Instancié le controleur et l'ajouter à la liste des controleurs de la montre.