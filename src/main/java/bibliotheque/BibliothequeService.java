package bibliotheque;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BibliothequeService {

    private final Connection conn;

    public BibliothequeService() {
        this.conn = DatabaseManager.getInstance().getConnection();
    }

    //  LIVRES
    public boolean ajouterLivre(Livre l) {
        String sql = "INSERT INTO livres (isbn, titre, auteur, genre, annee, quantite_totale, quantite_disponible) VALUES (?,?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, l.getIsbn());
            ps.setString(2, l.getTitre());
            ps.setString(3, l.getAuteur());
            ps.setString(4, l.getGenre());
            ps.setInt(5, l.getAnnee());
            ps.setInt(6, l.getQuantiteTotale());
            ps.setInt(7, l.getQuantiteDisponible());
            ps.executeUpdate();
            System.out.println("Livre \"" + l.getTitre() + "\" ajouté.");
            return true;
        } catch (SQLException e) {
            System.err.println("Erreur ajout livre : " + e.getMessage());
            return false;
        }
    }

    public List<Livre> listerLivres() {
        List<Livre> livres = new ArrayList<>();
        String sql = "SELECT * FROM livres ORDER BY titre";
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) livres.add(rsToLivre(rs));
        } catch (SQLException e) {
            System.err.println("Erreur listing livres : " + e.getMessage());
        }
        return livres;
    }

    public List<Livre> rechercherLivres(String motCle) {
        List<Livre> livres = new ArrayList<>();
        String sql = "SELECT * FROM livres WHERE titre LIKE ? OR auteur LIKE ? OR isbn LIKE ? OR genre LIKE ?";
        String pattern = "%" + motCle + "%";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 1; i <= 4; i++) ps.setString(i, pattern);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) livres.add(rsToLivre(rs));
        } catch (SQLException e) {
            System.err.println("Erreur recherche : " + e.getMessage());
        }
        return livres;
    }

    public Livre trouverLivrePарId(int id) {
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM livres WHERE id=?")) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rsToLivre(rs);
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
        return null;
    }

    public boolean modifierLivre(Livre l) {
        String sql = "UPDATE livres SET isbn=?, titre=?, auteur=?, genre=?, annee=?, quantite_totale=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, l.getIsbn());
            ps.setString(2, l.getTitre());
            ps.setString(3, l.getAuteur());
            ps.setString(4, l.getGenre());
            ps.setInt(5, l.getAnnee());
            ps.setInt(6, l.getQuantiteTotale());
            ps.setInt(7, l.getId());
            int rows = ps.executeUpdate();
            if (rows > 0) System.out.println("Livre modifié.");
            return rows > 0;
        } catch (SQLException e) {
            System.err.println("Erreur modification : " + e.getMessage());
            return false;
        }
    }

    public boolean supprimerLivre(int id) {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM livres WHERE id=?")) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            if (rows > 0) System.out.println("Livre supprimé.");
            return rows > 0;
        } catch (SQLException e) {
            System.err.println("Erreur suppression : " + e.getMessage());
            return false;
        }
    }

    //  MEMBRES
    public boolean ajouterMembre(Membre m) {
        String sql = "INSERT INTO membres (nom, prenom, email, telephone, date_inscription, actif) VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getNom());
            ps.setString(2, m.getPrenom());
            ps.setString(3, m.getEmail());
            ps.setString(4, m.getTelephone());
            ps.setString(5, DatabaseManager.fromLocalDate(m.getDateInscription()));
            ps.setInt(6, m.isActif() ? 1 : 0);
            ps.executeUpdate();
            System.out.println("Membre \"" + m.getNomComplet() + "\" ajouté.");
            return true;
        } catch (SQLException e) {
            System.err.println("Erreur ajout membre : " + e.getMessage());
            return false;
        }
    }

    public List<Membre> listerMembres() {
        List<Membre> membres = new ArrayList<>();
        String sql = "SELECT * FROM membres ORDER BY nom, prenom";
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) membres.add(rsToMembre(rs));
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
        return membres;
    }

    public Membre trouverMembreParId(int id) {
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM membres WHERE id=?")) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rsToMembre(rs);
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
        return null;
    }

    public boolean modifierMembre(Membre m) {
        String sql = "UPDATE membres SET nom=?, prenom=?, email=?, telephone=?, actif=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getNom());
            ps.setString(2, m.getPrenom());
            ps.setString(3, m.getEmail());
            ps.setString(4, m.getTelephone());
            ps.setInt(5, m.isActif() ? 1 : 0);
            ps.setInt(6, m.getId());
            int rows = ps.executeUpdate();
            if (rows > 0) System.out.println("Membre modifié.");
            return rows > 0;
        } catch (SQLException e) {
            System.err.println(e.getMessage());
            return false;
        }
    }

    //  EMPRUNTS
    public boolean emprunterLivre(int livreId, int membreId) {
        Livre livre   = trouverLivrePарId(livreId);
        Membre membre = trouverMembreParId(membreId);

        if (livre == null)  { System.err.println("Livre introuvable.");  return false; }
        if (membre == null) { System.err.println("Membre introuvable."); return false; }
        if (!livre.estDisponible()) { System.err.println("Livre non disponible."); return false; }
        if (!membre.isActif())      { System.err.println("Membre inactif."); return false; }

        Emprunt e = new Emprunt(livreId, membreId);
        String sql = "INSERT INTO emprunts (livre_id, membre_id, date_emprunt, date_retour_prevue, rendu) VALUES (?,?,?,?,0)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, livreId);
            ps.setInt(2, membreId);
            ps.setString(3, DatabaseManager.fromLocalDate(e.getDateEmprunt()));
            ps.setString(4, DatabaseManager.fromLocalDate(e.getDateRetourPrevue()));
            ps.executeUpdate();
            // Décrémenter la disponibilité
            conn.createStatement().execute(
                "UPDATE livres SET quantite_disponible = quantite_disponible - 1 WHERE id = " + livreId);
            System.out.printf("Emprunt enregistré. Retour prévu le %s%n", e.getDateRetourPrevue());
            return true;
        } catch (SQLException ex) {
            System.err.println("Erreur emprunt : " + ex.getMessage());
            return false;
        }
    }

    public boolean retournerLivre(int empruntId) {
        String sqlSelect = "SELECT * FROM emprunts WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sqlSelect)) {
            ps.setInt(1, empruntId);
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) { System.err.println("Emprunt introuvable."); return false; }
            if (rs.getInt("rendu") == 1) { System.err.println("Déjà rendu."); return false; }

            LocalDate retour = LocalDate.now();
            LocalDate prevue = DatabaseManager.toLocalDate(rs.getString("date_retour_prevue"));
            Emprunt emprunt = rsToEmprunt(rs);
            emprunt.setDateRetourReelle(retour);
            emprunt.setRendu(true);
            double penalite = emprunt.calculerPenalite();

            String sqlUpdate = "UPDATE emprunts SET rendu=1, date_retour_reelle=?, penalite=? WHERE id=?";
            try (PreparedStatement pu = conn.prepareStatement(sqlUpdate)) {
                pu.setString(1, DatabaseManager.fromLocalDate(retour));
                pu.setDouble(2, penalite);
                pu.setInt(3, empruntId);
                pu.executeUpdate();
            }
            conn.createStatement().execute(
                "UPDATE livres SET quantite_disponible = quantite_disponible + 1 WHERE id = " + rs.getInt("livre_id"));

            System.out.printf("Retour enregistré le %s.%n", retour);
            if (penalite > 0) System.out.printf("Pénalité de retard : %.2f DH%n", penalite);
            return true;
        } catch (SQLException e) {
            System.err.println("Erreur retour : " + e.getMessage());
            return false;
        }
    }

    public List<Emprunt> listerEmpruntsEnCours() {
        return listerEmprunts("SELECT e.*, l.titre, m.nom || ' ' || m.prenom AS nom_membre " +
                "FROM emprunts e JOIN livres l ON e.livre_id = l.id " +
                "JOIN membres m ON e.membre_id = m.id WHERE e.rendu = 0 ORDER BY e.date_retour_prevue");
    }

    public List<Emprunt> listerTousLesEmprunts() {
        return listerEmprunts("SELECT e.*, l.titre, m.nom || ' ' || m.prenom AS nom_membre " +
                "FROM emprunts e JOIN livres l ON e.livre_id = l.id " +
                "JOIN membres m ON e.membre_id = m.id ORDER BY e.date_emprunt DESC");
    }

    public List<Emprunt> listerEmpruntsEnRetard() {
        String today = LocalDate.now().toString();
        return listerEmprunts("SELECT e.*, l.titre, m.nom || ' ' || m.prenom AS nom_membre " +
                "FROM emprunts e JOIN livres l ON e.livre_id = l.id " +
                "JOIN membres m ON e.membre_id = m.id " +
                "WHERE e.rendu = 0 AND e.date_retour_prevue < '" + today + "' ORDER BY e.date_retour_prevue");
    }

    private List<Emprunt> listerEmprunts(String sql) {
        List<Emprunt> emprunts = new ArrayList<>();
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Emprunt emp = rsToEmprunt(rs);
                try { emp.setTitreLivre(rs.getString("titre")); } catch (SQLException ignored) {}
                try { emp.setNomMembre(rs.getString("nom_membre")); } catch (SQLException ignored) {}
                emprunts.add(emp);
            }
        } catch (SQLException e) {
            System.err.println("Erreur listing : " + e.getMessage());
        }
        return emprunts;
    }

    //  STATISTIQUES
    public void afficherStatistiques() {
        try (Statement st = conn.createStatement()) {
            ResultSet rs;

            rs = st.executeQuery("SELECT COUNT(*) FROM livres");
            System.out.println("   Total livres       : " + rs.getInt(1));

            rs = st.executeQuery("SELECT SUM(quantite_disponible) FROM livres");
            System.out.println("  Livres disponibles : " + rs.getInt(1));

            rs = st.executeQuery("SELECT COUNT(*) FROM membres WHERE actif=1");
            System.out.println("  Membres actifs     : " + rs.getInt(1));

            rs = st.executeQuery("SELECT COUNT(*) FROM emprunts WHERE rendu=0");
            System.out.println("  Emprunts en cours  : " + rs.getInt(1));

            rs = st.executeQuery("SELECT COUNT(*) FROM emprunts WHERE rendu=0 AND date_retour_prevue < date('now')");
            System.out.println("  En retard          : " + rs.getInt(1));

            rs = st.executeQuery("SELECT SUM(penalite) FROM emprunts");
            System.out.printf("  Total pénalités    : %.2f MAD%n", rs.getDouble(1));
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
    }
    
    private Livre rsToLivre(ResultSet rs) throws SQLException {
        Livre l = new Livre();
        l.setId(rs.getInt("id"));
        l.setIsbn(rs.getString("isbn"));
        l.setTitre(rs.getString("titre"));
        l.setAuteur(rs.getString("auteur"));
        l.setGenre(rs.getString("genre"));
        l.setAnnee(rs.getInt("annee"));
        l.setQuantiteTotale(rs.getInt("quantite_totale"));
        l.setQuantiteDisponible(rs.getInt("quantite_disponible"));
        return l;
    }

    private Membre rsToMembre(ResultSet rs) throws SQLException {
        Membre m = new Membre();
        m.setId(rs.getInt("id"));
        m.setNom(rs.getString("nom"));
        m.setPrenom(rs.getString("prenom"));
        m.setEmail(rs.getString("email"));
        m.setTelephone(rs.getString("telephone"));
        m.setDateInscription(DatabaseManager.toLocalDate(rs.getString("date_inscription")));
        m.setActif(rs.getInt("actif") == 1);
        return m;
    }

    private Emprunt rsToEmprunt(ResultSet rs) throws SQLException {
        Emprunt e = new Emprunt();
        e.setId(rs.getInt("id"));
        e.setLivreId(rs.getInt("livre_id"));
        e.setMembreId(rs.getInt("membre_id"));
        e.setDateEmprunt(DatabaseManager.toLocalDate(rs.getString("date_emprunt")));
        e.setDateRetourPrevue(DatabaseManager.toLocalDate(rs.getString("date_retour_prevue")));
        e.setDateRetourReelle(DatabaseManager.toLocalDate(rs.getString("date_retour_reelle")));
        e.setRendu(rs.getInt("rendu") == 1);
        e.setPenalite(rs.getDouble("penalite"));
        return e;
    }
}
