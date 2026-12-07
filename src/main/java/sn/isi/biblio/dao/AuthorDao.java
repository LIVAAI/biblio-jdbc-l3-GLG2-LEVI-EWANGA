package sn.isi.biblio.dao;

import java.util.List;
import sn.isi.biblio.model.Author;

public interface AuthorDao extends GenericDao<Author, Integer> {
    /** Recherche partielle, insensible à la casse, sur le nom ou le prénom. */
    List<Author> findByName(String keyword);
}
