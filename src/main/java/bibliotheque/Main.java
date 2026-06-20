package bibliotheque;

import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static final Scanner sc = new Scanner(System.in);
    private static BibliothequeService service;

    public static void main(String[] args) {
        service = new BibliothequeService();
        menuPrincipal();
        DatabaseManager.getInstance().fermer();
        System.out.println("\nAu revoir !");
    }

    private static void menuPrincipal() {
        while (true) {
            System.out.println("\n"+"-".repeat(50));
            System.out.println("             MENU PRINCIPAL");
            System.out.println("-".repeat(50));
            System.out.println("  1. Gestion des Livres");
            System.out.println("  2. Gestion des Membres");
            System.out.println("  3. Gestion des Emprunts");
            System.out.println("  4. Statistiques");
            System.out.println("  0. Quitter");
            System.out.println("-".repeat(50));
            int choix = saisirInt("Votre choix : ");
            switch (choix) {
                case 1 -> menuLivres();
                case 2 -> menuMembres();
                case 3 -> menuEmprunts();
                case 4 -> afficherStats();
                case 0 -> { return; }
                default -> System.out.println(" Choix invalide.");
            }
        }
    }

    //  MENU LIVRES

    private static void menuLivres() {
        while (true) {
            System.out.println("\n---- LIVRES -------------------------");
            System.out.println("  1. Ajouter un livre");
            System.out.println("  2. Lister tous les livres");
            System.out.println("  3. Rechercher un livre");
            System.out.println("  4. Modifier un livre");
            System.out.println("  5. Supprimer un livre");
            System.out.println("  0. Retour");
            int choix = saisirInt("Choix : ");
            switch (choix) {
                case 1 -> ajouterLivre();
                case 2 -> afficherLivres(service.listerLivres());
                case 3 -> rechercherLivre();
                case 4 -> modifierLivre();
                case 5 -> supprimerLivre();
                case 0 -> { return; }
                default -> System.out.println("Choix invalide.");
            }
        }
    }

    private static void ajouterLivre() {
        System.out.println("\n--- Ajouter un livre ---");
        String isbn   = saisirTexte("ISBN       : ");
        String titre  = saisirTexte("Titre      : ");
        String auteur = saisirTexte("Auteur     : ");
        String genre  = saisirTexte("Genre      : ");
        int annee     = saisirInt("Année      : ");
        int quantite  = saisirInt("Quantité   : ");
        service.ajouterLivre(new Livre(isbn, titre, auteur, genre, annee, quantite));
    }

    private static void rechercherLivre() {
        String motCle = saisirTexte("Mot-clé (titre/auteur/isbn/genre) : ");
        afficherLivres(service.rechercherLivres(motCle));
    }

    private static void modifierLivre() {
        int id = saisirInt("ID du livre à modifier : ");
        Livre l = service.trouverLivrePарId(id);
        if (l == null) { System.err.println("Livre introuvable."); return; }
        System.out.println("Livre actuel : " + l);
        System.out.print("Nouveau titre (Enter = garder) : ");
        String t = sc.nextLine().trim();
        if (!t.isEmpty()) l.setTitre(t);
        System.out.print("Nouveau auteur (Enter = garder) : ");
        String a = sc.nextLine().trim();
        if (!a.isEmpty()) l.setAuteur(a);
        System.out.print("Nouveau genre (Enter = garder) : ");
        String g = sc.nextLine().trim();
        if (!g.isEmpty()) l.setGenre(g);
        service.modifierLivre(l);
    }

    private static void supprimerLivre() {
        int id = saisirInt("ID du livre à supprimer : ");
        System.out.print("Confirmer la suppression ? (o/n) : ");
        if (sc.nextLine().trim().equalsIgnoreCase("o")) {
            service.supprimerLivre(id);
        }
    }

    private static void afficherLivres(List<Livre> livres) {
        if (livres.isEmpty()) { System.out.println("Aucun livre trouvé."); return; }
        System.out.println("\n" + "-".repeat(110));
        System.out.printf("%-5s | %-15s | %-30s | %-20s | %-12s | %-4s | %s%n",
                "ID", "ISBN", "Titre", "Auteur", "Genre", "Année", "Dispo");
        System.out.println("-".repeat(110));
        livres.forEach(System.out::println);
        System.out.println("-".repeat(110));
        System.out.println("Total : " + livres.size() + " livre(s)");
    }

    //  MENU MEMBRES

    private static void menuMembres() {
        while (true) {
            System.out.println("\n--------  MEMBRES -----------------------");
            System.out.println("  1. Ajouter un membre");
            System.out.println("  2. Lister tous les membres");
            System.out.println("  3. Modifier un membre");
            System.out.println("  4. Désactiver un membre");
            System.out.println("  5. Activer un membre");
            System.out.println("  0. Retour");
            int choix = saisirInt("Choix : ");
            switch (choix) {
                case 1 -> ajouterMembre();
                case 2 -> afficherMembres(service.listerMembres());
                case 3 -> modifierMembre();
                case 4 -> desactiverMembre();
                case 5 -> activerMembre();
                case 0 -> { return; }
                default -> System.out.println("Choix invalide.");
            }
        }
    }

    private static void ajouterMembre() {
        System.out.println("\n---- Ajouter un membre -----");
        String nom       = saisirTexte("Nom        : ");
        String prenom    = saisirTexte("Prénom     : ");
        String email     = saisirTexte("Email      : ");
        String telephone = saisirTexte("Téléphone  : ");
        service.ajouterMembre(new Membre(nom, prenom, email, telephone));
    }

    private static void modifierMembre() {
        int id = saisirInt("ID du membre à modifier : ");
        Membre m = service.trouverMembreParId(id);
        if (m == null) { System.err.println("Membre introuvable."); return; }
        System.out.println("Membre actuel : " + m);
        System.out.print("Nouveau email (Enter = garder) : ");
        String e = sc.nextLine().trim();
        if (!e.isEmpty()) m.setEmail(e);
        System.out.print("Nouveau téléphone (Enter = garder) : ");
        String t = sc.nextLine().trim();
        if (!t.isEmpty()) m.setTelephone(t);
        service.modifierMembre(m);
    }

    private static void desactiverMembre() {
        int id = saisirInt("ID du membre à désactiver : ");
        Membre m = service.trouverMembreParId(id);
        if (m == null) { System.err.println("Membre introuvable."); return; }
        m.setActif(false);
        service.modifierMembre(m);
        System.out.println("Membre désactivé.");
    }

    private static void activerMembre() {
        int id = saisirInt("ID du membre à activer : ");
        Membre m = service.trouverMembreParId(id);
        if (m == null) { System.err.println("Membre introuvable."); return; }
        m.setActif(true);
        service.modifierMembre(m);
        System.out.println("Membre activé.");
    }

    private static void afficherMembres(List<Membre> membres) {
        if (membres.isEmpty()) { System.out.println("Aucun membre trouvé."); return; }
        System.out.println("\n" + "-".repeat(110));
        System.out.printf("%-5s | %-15s | %-15s | %-30s | %-15s | %-12s | %s%n",
                "ID", "Nom", "Prénom", "Email", "Téléphone", "Inscription", "Statut");
        System.out.println("-".repeat(110));
        membres.forEach(System.out::println);
        System.out.println("-".repeat(110));
        System.out.println("Total : " + membres.size() + " membre(s)");
    }

    private static void menuEmprunts() {
        while (true) {
            System.out.println("\n----- EMPRUNTS -----------------------");
            System.out.println("  1. Nouvel emprunt");
            System.out.println("  2. Retour d'un livre");
            System.out.println("  3. Emprunts en cours");
            System.out.println("  4. Historique complet");
            System.out.println("  5. Emprunts en retard ⚠");
            System.out.println("  0. Retour");
            int choix = saisirInt("Choix : ");
            switch (choix) {
                case 1 -> nouvelEmprunt();
                case 2 -> retourLivre();
                case 3 -> afficherEmprunts(service.listerEmpruntsEnCours(), "EMPRUNTS EN COURS");
                case 4 -> afficherEmprunts(service.listerTousLesEmprunts(), "HISTORIQUE DES EMPRUNTS");
                case 5 -> afficherEmprunts(service.listerEmpruntsEnRetard(), "EMPRUNTS EN RETARD");
                case 0 -> { return; }
                default -> System.out.println("Choix invalide.");
            }
        }
    }

    private static void nouvelEmprunt() {
        System.out.println("\n-- Nouvel emprunt --");
        afficherLivres(service.listerLivres());
        int livreId  = saisirInt("ID du livre  : ");
        afficherMembres(service.listerMembres());
        int membreId = saisirInt("ID du membre : ");
        service.emprunterLivre(livreId, membreId);
    }

    private static void retourLivre() {
        afficherEmprunts(service.listerEmpruntsEnCours(), "EMPRUNTS EN COURS");
        int empruntId = saisirInt("ID de l'emprunt à clôturer : ");
        service.retournerLivre(empruntId);
    }

    private static void afficherEmprunts(List<Emprunt> emprunts, String titre) {
        System.out.println("\n--- " + titre + " ---");
        if (emprunts.isEmpty()) { System.out.println("Aucun emprunt."); return; }
        System.out.println("-".repeat(110));
        emprunts.forEach(System.out::println);
        System.out.println("-".repeat(110));
        System.out.println("Total : " + emprunts.size());
    }

    private static void afficherStats() {
        System.out.println("\n--- STATISTIQUES ---------------------------");
        service.afficherStatistiques();
    }

    private static String saisirTexte(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }

    private static int saisirInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                int v = Integer.parseInt(sc.nextLine().trim());
                return v;
            } catch (NumberFormatException e) {
                System.out.println("Veuillez entrer un nombre entier.");
            }
        }
    }
}
