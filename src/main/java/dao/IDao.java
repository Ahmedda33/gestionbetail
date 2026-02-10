package dao;

import java.sql.SQLException;
import java.util.List;

/**
 * Interface générique DAO (Data Access Object)
 * Fournit les opérations CRUD de base pour les entités
 *
 * @param <T> le type d'entité gérée par ce DAO
 */
public interface IDao<T> {
    /**
     * Insère une nouvelle entité dans la base de données
     *
     * @param entity l'entité à insérer
     * @throws SQLException en cas d'erreur de base de données
     */
    void create(T entity) throws SQLException;

    /**
     * Récupère une entité par son identifiant
     *
     * @param id l'identifiant de l'entité
     * @return l'entité trouvée ou null
     * @throws SQLException en cas d'erreur de base de données
     */
    T read(int id) throws SQLException;

    /**
     * Récupère toutes les entités
     *
     * @return liste de toutes les entités
     * @throws SQLException en cas d'erreur de base de données
     */
    List<T> readAll() throws SQLException;

    /**
     * Met à jour une entité existante
     *
     * @param entity l'entité à mettre à jour
     * @throws SQLException en cas d'erreur de base de données
     */
    void update(T entity) throws SQLException;

    /**
     * Supprime une entité par son identifiant
     *
     * @param id l'identifiant de l'entité à supprimer
     * @throws SQLException en cas d'erreur de base de données
     */
    void delete(int id) throws SQLException;

    /**
     * Compte le nombre total d'entités
     *
     * @return le nombre total d'entités
     * @throws SQLException en cas d'erreur de base de données
     */
    int count() throws SQLException;
}
