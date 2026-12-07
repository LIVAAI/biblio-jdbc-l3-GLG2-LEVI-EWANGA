package sn.isi.biblio.service;

import java.util.List;
import sn.isi.biblio.dao.CategoryDao;
import sn.isi.biblio.dao.CategoryDaoImpl;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Category;
import sn.isi.biblio.model.CategoryCount;

public class CategoryService {

    private final CategoryDao categoryDao;

    public CategoryService() {
        this(new CategoryDaoImpl());
    }

    public CategoryService(CategoryDao categoryDao) {
        this.categoryDao = categoryDao;
    }

    public Category create(String label) {
        String clean = Validation.requireText(label, "Le libellé", 100);
        Validation.require(categoryDao.findByLabel(clean).isEmpty(),
                "La catégorie « " + clean + " » existe déjà.");
        try {
            return categoryDao.save(new Category(clean));
        } catch (DaoException e) {
            throw uniqueOrRethrow(e, clean);
        }
    }

    public Category rename(int id, String newLabel) {
        Category category = get(id);
        String clean = Validation.requireText(newLabel, "Le libellé", 100);
        categoryDao.findByLabel(clean).ifPresent(other -> {
            if (other.getId() != id) {
                throw new BusinessRuleException("La catégorie « " + clean + " » existe déjà.");
            }
        });
        category.setLabel(clean);
        try {
            categoryDao.update(category);
        } catch (DaoException e) {
            throw uniqueOrRethrow(e, clean);
        }
        return category;
    }

    /** Refuse la suppression d'une catégorie qui contient encore des livres. */
    public void delete(int id) {
        Category category = get(id);
        int books = categoryDao.countBooks(id);
        if (books > 0) {
            throw new BusinessRuleException("Suppression refusée : la catégorie « " + category.getLabel()
                    + " » contient encore " + books + " livre(s).");
        }
        categoryDao.deleteById(id);
    }

    public Category get(int id) {
        return categoryDao.findById(id)
                .orElseThrow(() -> new BusinessRuleException("Catégorie introuvable (id " + id + ")."));
    }

    public List<Category> findAll() {
        return categoryDao.findAll();
    }

    public List<CategoryCount> listWithBookCount() {
        return categoryDao.findAllWithBookCount();
    }

    private RuntimeException uniqueOrRethrow(DaoException e, String label) {
        return e.isConstraintViolation()
                ? new BusinessRuleException("La catégorie « " + label + " » existe déjà.")
                : e;
    }
}
