package sn.isi.biblio.dao;

import java.util.List;
import java.util.Optional;
import sn.isi.biblio.model.Category;
import sn.isi.biblio.model.CategoryCount;

public interface CategoryDao extends GenericDao<Category, Integer> {
    Optional<Category> findByLabel(String label);
    List<CategoryCount> findAllWithBookCount();
    int countBooks(int categoryId);
}
