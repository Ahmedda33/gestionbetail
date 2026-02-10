package services;

import dao.BetailDao;
import dao.IBetailDao;
import entities.Betail;

import java.sql.SQLException;
import java.util.List;

/**
 * Service métier pour la gestion des animaux (Betail)
 * Utilise le pattern DAO et implémente l'interface IService
 */
public class BetailService implements IService<Betail> {

    private final IBetailDao betailDao;

    /**
     * Constructeur par défaut - initialise le DAO Betail
     */
    public BetailService() {
        this.betailDao = new BetailDao();
    }

    /**
     * Constructeur avec injection de dépendance
     * Permet de tester avec un DAO mock
     */
    public BetailService(IBetailDao betailDao) {
        this.betailDao = betailDao;
    }

    @Override
    public void ajouter(Betail betail) throws SQLException {
        betailDao.create(betail);
    }

    @Override
    public void modifier(Betail betail) throws SQLException {
        betailDao.update(betail);
    }

    @Override
    public void supprimer(int id) throws SQLException {
        betailDao.delete(id);
    }

    @Override
    public List<Betail> afficher() throws SQLException {
        return betailDao.readAll();
    }

    // Méthodes supplémentaires
    public List<Betail> rechercherParType(String type) throws SQLException {
        return betailDao.findByType(type);
    }

    public List<Betail> rechercherParEtatSante(String etatSante) throws SQLException {
        return betailDao.findByEtatSante(etatSante);
    }

    public List<Betail> rechercherParParcelle(int parcelleId) throws SQLException {
        return betailDao.findByParcelle(parcelleId);
    }

    public int compterAnimaux() throws SQLException {
        return betailDao.count();
    }

    public Betail obtenirParId(int id) throws SQLException {
        return betailDao.read(id);
    }
}