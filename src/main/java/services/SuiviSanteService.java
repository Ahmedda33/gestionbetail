package services;

import dao.ISuiviSanteDao;
import dao.SuiviSanteDao;
import entities.SuiviSante;

import java.sql.SQLException;
import java.util.List;

/**
 * Service métier pour la gestion des suivis de santé
 * Utilise le pattern DAO et implémente l'interface IService
 */
public class SuiviSanteService implements IService<SuiviSante> {

    private final ISuiviSanteDao suiviSanteDao;

    /**
     * Constructeur par défaut - initialise le DAO SuiviSante
     */
    public SuiviSanteService() {
        this.suiviSanteDao = new SuiviSanteDao();
    }

    /**
     * Constructeur avec injection de dépendance
     * Permet de tester avec un DAO mock
     */
    public SuiviSanteService(ISuiviSanteDao suiviSanteDao) {
        this.suiviSanteDao = suiviSanteDao;
    }

    @Override
    public void ajouter(SuiviSante suivi) throws SQLException {
        suiviSanteDao.create(suivi);
    }

    @Override
    public void modifier(SuiviSante suivi) throws SQLException {
        suiviSanteDao.update(suivi);
    }

    @Override
    public void supprimer(int id) throws SQLException {
        suiviSanteDao.delete(id);
    }

    @Override
    public List<SuiviSante> afficher() throws SQLException {
        return suiviSanteDao.readAll();
    }

    // Méthodes supplémentaires
    public List<SuiviSante> getSuivisParAnimal(int idBetail) throws SQLException {
        return suiviSanteDao.findByBetailOrderByDate(idBetail);
    }

    public List<SuiviSante> getSuivisParVeterinaire(String veterinaire) throws SQLException {
        return suiviSanteDao.findByVeterinaire(veterinaire);
    }

    public List<SuiviSante> getSuivisParAnimalNonTries(int idBetail) throws SQLException {
        return suiviSanteDao.findByBetail(idBetail);
    }

    public int compterSuivis() throws SQLException {
        return suiviSanteDao.count();
    }

    public SuiviSante obtenirParId(int id) throws SQLException {
        return suiviSanteDao.read(id);
    }
}