package bibliotheque;

public class Livre {
    private int id;
    private String isbn;
    private String titre;
    private String auteur;
    private String genre;
    private int annee;
    private int quantiteTotale;
    private int quantiteDisponible;

    public Livre() {}

    public Livre(String isbn, String titre, String auteur, String genre, int annee, int quantite) {
        this.isbn = isbn;
        this.titre = titre;
        this.auteur = auteur;
        this.genre = genre;
        this.annee = annee;
        this.quantiteTotale = quantite;
        this.quantiteDisponible = quantite;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }

    public String getAuteur() { return auteur; }
    public void setAuteur(String auteur) { this.auteur = auteur; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    public int getAnnee() { return annee; }
    public void setAnnee(int annee) { this.annee = annee; }

    public int getQuantiteTotale() { return quantiteTotale; }
    public void setQuantiteTotale(int quantiteTotale) { this.quantiteTotale = quantiteTotale; }

    public int getQuantiteDisponible() { return quantiteDisponible; }
    public void setQuantiteDisponible(int quantiteDisponible) { this.quantiteDisponible = quantiteDisponible; }

    public boolean estDisponible() {
        return quantiteDisponible > 0;
    }

    @Override
    public String toString() {
        return String.format("%-5d | %-15s | %-30s | %-20s | %-12s | %d | Dispo: %d/%d",
                id, isbn, titre, auteur, genre, annee, quantiteDisponible, quantiteTotale);
    }
}
