package dao;

import entities.SuiviSante;
import java.sql.SQLException;
import java.util.List;

/**
 * Interface spécifique pour l'accès aux données des suivis de santé
 * Extend IDao avec des méthodes additionnelles spécifiques aux suivis
 */
public interface ISuiviSanteDao extends IDao<SuiviSante> {
    /**
     * Récupère tous les suivis de santé pour un animal spécifique
     *
     * @param idBetail l'identifiant de l'animal
     * @return liste des suivis de santé de l'animal
     * @throws SQLException en cas d'erreur de base de données
     */
    List<SuiviSante> findByBetail(int idBetail) throws SQLException;

    /**
     * Récupère tous les suivis de santé d'un vétérinaire spécifique
     *
     * @param veterinaire le nom du vétérinaire
     * @return liste des suivis effectués par ce vétérinaire
     * @throws SQLException en cas d'erreur de base de données
     */
    List<SuiviSante> findByVeterinaire(String veterinaire) throws SQLException;

    /**
     * Récupère les suivis de santé pour un animal, triés par date décroissante
     *
     * @param idBetail l'identifiant de l'animal
     * @return liste des suivis de santé triés par date
     * @throws SQLException en cas d'erreur de base de données
     */
    List<SuiviSante> findByBetailOrderByDate(int idBetail) throws SQLException;
}
