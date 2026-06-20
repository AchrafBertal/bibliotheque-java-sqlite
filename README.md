# Gestion de Bibliothèque — Java + SQLite

## Fonctionnalités

| Module | Fonctionnalités |
|--------|----------------|
| Livres | Ajouter, Lister, Rechercher, Modifier, Supprimer |
| Membres | Ajouter, Lister, Modifier, Désactiver |
| Emprunts | Emprunter, Retourner, Historique, Retards, Pénalités |
| Stats | Totaux, disponibilités, retards, pénalités |

## Lancer le projet dans IntelliJ IDEA

### 1. Ouvrir le projet
- Lancez IntelliJ IDEA
- **File → Open** -> sélectionnez le dossier `bibliotheque/`
- IntelliJ détecte automatiquement le `pom.xml` -> cliquez **"Open as Maven Project"**

### 2. Télécharger les dépendances Maven
- Attendez qu'IntelliJ télécharge SQLite JDBC automatiquement
- Ou cliquez sur l'icône Maven (barre droite) → **Reload All Maven Projects**

### 3. Lancer l'application
- Ouvrez `src/main/java/bibliotheque/Main.java`
- Cliquez sur le ▶ vert à côté de `public static void main`
- Ou : **Run → Run 'Main'**

## Base de données
- Le fichier `bibliotheque.db` est créé automatiquement à la racine du projet lors du premier lancement.
- Vous pouvez l'inspecter avec [DB Browser for SQLite](https://sqlitebrowser.org/) ou le plugin **Database Tools** d'IntelliJ.

## Règles métier
- Durée d'emprunt : **14 jours**
- Pénalité de retard : **2,00 MAD / jour**
- Un membre **inactif** ne peut pas emprunter
- Un livre avec `quantité disponible = 0` n'est pas empruntable

## Technologies
- **Java 17**
- **SQLite** via `org.xerial:sqlite-jdbc:3.45.1.0`
- **Maven** pour la gestion de projet
