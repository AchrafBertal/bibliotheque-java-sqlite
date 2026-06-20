package bibliotheque;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Emprunt {
    private int id;
    private int livreId;
    private int membreId;
    private String titreLivre;
    private String nomMembre;
    private LocalDate dateEmprunt;
    private LocalDate dateRetourPrevue;
    private LocalDate dateRetourReelle;
    private boolean rendu;
    private double penalite;

    private static final int DUREE_EMPRUNT_JOURS = 14;
    private static final double PENALITE_PAR_JOUR = 2.0;

    public Emprunt() {}

    public Emprunt(int livreId, int membreId) {
        this.livreId = livreId;
        this.membreId = membreId;
        this.dateEmprunt = LocalDate.now();
        this.dateRetourPrevue = LocalDate.now().plusDays(DUREE_EMPRUNT_JOURS);
        this.rendu = false;
        this.penalite = 0.0;
    }

    public double calculerPenalite() {
        LocalDate dateRef = rendu ? dateRetourReelle : LocalDate.now();
        if (dateRef.isAfter(dateRetourPrevue)) {
            long joursRetard = ChronoUnit.DAYS.between(dateRetourPrevue, dateRef);
            return joursRetard * PENALITE_PAR_JOUR;
        }
        return 0.0;
    }

    public boolean estEnRetard() {
        if (rendu) return false;
        return LocalDate.now().isAfter(dateRetourPrevue);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getLivreId() { return livreId; }
    public void setLivreId(int livreId) { this.livreId = livreId; }

    public int getMembreId() { return membreId; }
    public void setMembreId(int membreId) { this.membreId = membreId; }

    public String getTitreLivre() { return titreLivre; }
    public void setTitreLivre(String titreLivre) { this.titreLivre = titreLivre; }

    public String getNomMembre() { return nomMembre; }
    public void setNomMembre(String nomMembre) { this.nomMembre = nomMembre; }

    public LocalDate getDateEmprunt() { return dateEmprunt; }
    public void setDateEmprunt(LocalDate dateEmprunt) { this.dateEmprunt = dateEmprunt; }

    public LocalDate getDateRetourPrevue() { return dateRetourPrevue; }
    public void setDateRetourPrevue(LocalDate dateRetourPrevue) { this.dateRetourPrevue = dateRetourPrevue; }

    public LocalDate getDateRetourReelle() { return dateRetourReelle; }
    public void setDateRetourReelle(LocalDate dateRetourReelle) { this.dateRetourReelle = dateRetourReelle; }

    public boolean isRendu() { return rendu; }
    public void setRendu(boolean rendu) { this.rendu = rendu; }

    public double getPenalite() { return penalite; }
    public void setPenalite(double penalite) { this.penalite = penalite; }

    @Override
    public String toString() {
        String statut = rendu ? "Rendu" : (estEnRetard() ? "EN RETARD" : "En cours");
        return String.format("%-5d | %-25s | %-20s | %s -> %s | %s | Pénalité: %.2f DH",
                id,
                titreLivre != null ? titreLivre : "Livre #" + livreId,
                nomMembre != null ? nomMembre : "Membre #" + membreId,
                dateEmprunt, dateRetourPrevue,
                statut, calculerPenalite());
    }
}
