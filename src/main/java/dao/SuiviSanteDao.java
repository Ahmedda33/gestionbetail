package dao;

import entities.SuiviSante;
import utils.MyDataBase;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Implémentation DAO pour l'entité SuiviSante
 * Gère toutes les opérations CRUD sur la table suivi_sante
 */
public class SuiviSanteDao implements ISuiviSanteDao {

    private final Connection connection;

    public SuiviSanteDao() {
        this.connection = MyDataBase.getInstance().getConnection();
    }

    @Override
    public void create(SuiviSante suivi) throws SQLException {
        String query = "INSERT INTO suivi_sante (date_suivi, diagnostic, traitement, veterinaire, observations, id_betail) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setDate(1, Date.valueOf(suivi.getDate_suivi()));
            pst.setString(2, suivi.getDiagnostic());
            pst.setString(3, suivi.getTraitement());
            pst.setString(4, suivi.getVeterinaire());
            pst.setString(5, suivi.getObservations());
            pst.setInt(6, suivi.getId_betail());

            pst.executeUpdate();
            System.out.println("✅ Suivi santé ajouté avec succès !");
        }
    }

    @Override
    public SuiviSante read(int id) throws SQLException {
        String query = "SELECT * FROM suivi_sante WHERE id_suivi = ?";

        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, id);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                return mapResultSetToSuiviSante(rs);
            }
        }
        return null;
    }

    @Override
    public List<SuiviSante> readAll() throws SQLException {
        List<SuiviSante> suivis = new ArrayList<>();
        
        if (connection == null || connection.isClosed()) {
            System.err.println("❌ Erreur: Connexion à la base de données non disponible !");
            throw new SQLException("Connexion à la base de données fermée ou indisponible");
        }
        
        String query = "SELECT * FROM suivi_sante";

        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(query)) {

            while (rs.next()) {
                suivis.add(mapResultSetToSuiviSante(rs));
            }
        }
        return suivis;
    }

    @Override
    public void update(SuiviSante suivi) throws SQLException {
        String query = "UPDATE suivi_sante SET date_suivi=?, diagnostic=?, traitement=?, " +
                "veterinaire=?, observations=?, id_betail=? WHERE id_suivi=?";

        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setDate(1, Date.valueOf(suivi.getDate_suivi()));
            pst.setString(2, suivi.getDiagnostic());
            pst.setString(3, suivi.getTraitement());
            pst.setString(4, suivi.getVeterinaire());
            pst.setString(5, suivi.getObservations());
            pst.setInt(6, suivi.getId_betail());
            pst.setInt(7, suivi.getId_suivi());

            int rows = pst.executeUpdate();
            if (rows > 0) {
                System.out.println("✅ Suivi santé modifié avec succès !");
            }
        }
    }

    @Override
    public void delete(int id) throws SQLException {
        String query = "DELETE FROM suivi_sante WHERE id_suivi=?";

        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, id);

            int rows = pst.executeUpdate();
            if (rows > 0) {
                System.out.println("✅ Suivi santé supprimé avec succès !");
            } else {
                System.out.println("❌ Aucun suivi trouvé avec l'ID: " + id);
            }
        }
    }

    @Override
    public int count() throws SQLException {
        String query = "SELECT COUNT(*) as total FROM suivi_sante";

        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(query)) {

            if (rs.next()) {
                return rs.getInt("total");
            }
        }
        return 0;
    }

    @Override
    public List<SuiviSante> findByBetail(int idBetail) throws SQLException {
        List<SuiviSante> suivis = new ArrayList<>();
        String query = "SELECT * FROM suivi_sante WHERE id_betail = ?";

        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, idBetail);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                suivis.add(mapResultSetToSuiviSante(rs));
            }
        }
        return suivis;
    }

    @Override
    public List<SuiviSante> findByVeterinaire(String veterinaire) throws SQLException {
        List<SuiviSante> suivis = new ArrayList<>();
        String query = "SELECT * FROM suivi_sante WHERE veterinaire LIKE ?";

        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setString(1, "%" + veterinaire + "%");
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                suivis.add(mapResultSetToSuiviSante(rs));
            }
        }
        return suivis;
    }

    @Override
    public List<SuiviSante> findByBetailOrderByDate(int idBetail) throws SQLException {
        List<SuiviSante> suivis = new ArrayList<>();
        String query = "SELECT * FROM suivi_sante WHERE id_betail = ? ORDER BY date_suivi DESC";

        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, idBetail);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                suivis.add(mapResultSetToSuiviSante(rs));
            }
        }
        return suivis;
    }

    /**
     * Méthode utilitaire pour mapper un ResultSet à un objet SuiviSante
     */
    private SuiviSante mapResultSetToSuiviSante(ResultSet rs) throws SQLException {
        SuiviSante suivi = new SuiviSante();
        suivi.setId_suivi(rs.getInt("id_suivi"));
        suivi.setDate_suivi(rs.getDate("date_suivi").toLocalDate());
        suivi.setDiagnostic(rs.getString("diagnostic"));
        suivi.setTraitement(rs.getString("traitement"));
        suivi.setVeterinaire(rs.getString("veterinaire"));
        suivi.setObservations(rs.getString("observations"));
        suivi.setId_betail(rs.getInt("id_betail"));
        return suivi;
    }
}
