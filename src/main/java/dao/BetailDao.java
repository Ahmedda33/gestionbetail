package dao;

import entities.Betail;
import utils.MyDataBase;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Implémentation DAO pour l'entité Betail
 * Gère toutes les opérations CRUD sur la table betail
 */
public class BetailDao implements IBetailDao {

    private final Connection connection;

    public BetailDao() {
        this.connection = MyDataBase.getInstance().getConnection();
    }

    @Override
    public void create(Betail betail) throws SQLException {
        String query = "INSERT INTO betail (type, sexe, race, age, poids, etat_sante, date_acquisition, parcelle_id) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setString(1, betail.getType());
            pst.setString(2, betail.getSexe());
            pst.setString(3, betail.getRace());
            pst.setInt(4, betail.getAge());
            pst.setDouble(5, betail.getPoids());
            pst.setString(6, betail.getEtat_sante());
            pst.setDate(7, Date.valueOf(betail.getDate_acquisition()));
            pst.setInt(8, betail.getParcelle_id());

            pst.executeUpdate();
            System.out.println("✅ Animal ajouté avec succès !");
        }
    }

    @Override
    public Betail read(int id) throws SQLException {
        String query = "SELECT * FROM betail WHERE id_betail = ?";

        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, id);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                return mapResultSetToBetail(rs);
            }
        }
        return null;
    }

    @Override
    public List<Betail> readAll() throws SQLException {
        List<Betail> animaux = new ArrayList<>();
        
        if (connection == null || connection.isClosed()) {
            System.err.println("❌ Erreur: Connexion à la base de données non disponible !");
            throw new SQLException("Connexion à la base de données fermée ou indisponible");
        }
        
        String query = "SELECT * FROM betail";

        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(query)) {

            while (rs.next()) {
                animaux.add(mapResultSetToBetail(rs));
            }
        }
        return animaux;
    }

    @Override
    public void update(Betail betail) throws SQLException {
        String query = "UPDATE betail SET type=?, sexe=?, race=?, age=?, poids=?, " +
                "etat_sante=?, date_acquisition=?, parcelle_id=? WHERE id_betail=?";

        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setString(1, betail.getType());
            pst.setString(2, betail.getSexe());
            pst.setString(3, betail.getRace());
            pst.setInt(4, betail.getAge());
            pst.setDouble(5, betail.getPoids());
            pst.setString(6, betail.getEtat_sante());
            pst.setDate(7, Date.valueOf(betail.getDate_acquisition()));
            pst.setInt(8, betail.getParcelle_id());
            pst.setInt(9, betail.getId_betail());

            int rows = pst.executeUpdate();
            if (rows > 0) {
                System.out.println("✅ Animal modifié avec succès !");
            }
        }
    }

    @Override
    public void delete(int id) throws SQLException {
        String query = "DELETE FROM betail WHERE id_betail=?";

        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, id);

            int rows = pst.executeUpdate();
            if (rows > 0) {
                System.out.println("✅ Animal supprimé avec succès !");
            } else {
                System.out.println("❌ Aucun animal trouvé avec l'ID: " + id);
            }
        }
    }

    @Override
    public int count() throws SQLException {
        String query = "SELECT COUNT(*) as total FROM betail";

        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(query)) {

            if (rs.next()) {
                return rs.getInt("total");
            }
        }
        return 0;
    }

    @Override
    public List<Betail> findByType(String type) throws SQLException {
        List<Betail> animaux = new ArrayList<>();
        String query = "SELECT * FROM betail WHERE type LIKE ?";

        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setString(1, "%" + type + "%");
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                animaux.add(mapResultSetToBetail(rs));
            }
        }
        return animaux;
    }

    @Override
    public List<Betail> findByEtatSante(String etatSante) throws SQLException {
        List<Betail> animaux = new ArrayList<>();
        String query = "SELECT * FROM betail WHERE etat_sante LIKE ?";

        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setString(1, "%" + etatSante + "%");
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                animaux.add(mapResultSetToBetail(rs));
            }
        }
        return animaux;
    }

    @Override
    public List<Betail> findByParcelle(int parcelleId) throws SQLException {
        List<Betail> animaux = new ArrayList<>();
        String query = "SELECT * FROM betail WHERE parcelle_id = ?";

        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, parcelleId);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                animaux.add(mapResultSetToBetail(rs));
            }
        }
        return animaux;
    }

    /**
     * Méthode utilitaire pour mapper un ResultSet à un objet Betail
     */
    private Betail mapResultSetToBetail(ResultSet rs) throws SQLException {
        Betail betail = new Betail();
        betail.setId_betail(rs.getInt("id_betail"));
        betail.setType(rs.getString("type"));
        betail.setSexe(rs.getString("sexe"));
        betail.setRace(rs.getString("race"));
        betail.setAge(rs.getInt("age"));
        betail.setPoids(rs.getDouble("poids"));
        betail.setEtat_sante(rs.getString("etat_sante"));
        betail.setDate_acquisition(rs.getDate("date_acquisition").toLocalDate());
        betail.setParcelle_id(rs.getInt("parcelle_id"));
        return betail;
    }
}
