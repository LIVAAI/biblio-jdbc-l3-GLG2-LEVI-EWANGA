package sn.isi.biblio.dao;

import java.util.List;
import java.util.Optional;

/** Contrat CRUD commun à tous les DAO. */
public interface GenericDao<T, ID> {
    T save(T entity);               // INSERT, renvoie l'entité avec son id généré
    Optional<T> findById(ID id);
    List<T> findAll();
    boolean update(T entity);
    boolean deleteById(ID id);
}
