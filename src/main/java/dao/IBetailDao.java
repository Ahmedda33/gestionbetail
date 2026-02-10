package dao;

import entities.Betail;
import java.sql.SQLException;
import java.util.List;

/**
 * Interface spécifique pour l'accès aux données des animaux (Betail)
 * Extend IDao avec des méthodes additionnelles spécifiques aux animaux
 */
public interface IBetailDao extends IDao<Betail> {
    /**
     * Recherche les animaux par type
     *
     * @param type le type d'animal (Bovin, Ovin, etc.)
     * @return liste des animaux du type spécifié
     * @throws SQLException en cas d'erreur de base de données
     */
    List<Betail> findByType(String type) throws SQLException;

    /**
     * Recherche les animaux par état de santé
     *
     * @param etatSante l'état de santé
     * @return liste des animaux avec cet état de santé
     * @throws SQLException en cas d'erreur de base de données
     */
    List<Betail> findByEtatSante(String etatSante) throws SQLException;

    /**
     * Récupère les animaux d'une parcelle spécifique
     *
     * @param parcelleId l'identifiant de la parcelle
     * @return liste des animaux de la parcelle
     * @throws SQLException en cas d'erreur de base de données
     */
    List<Betail> findByParcelle(int parcelleId) throws SQLException;
}
