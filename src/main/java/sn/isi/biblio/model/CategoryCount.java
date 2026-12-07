package sn.isi.biblio.model;

/** Une catégorie avec le nombre de livres qu'elle contient. */
public record CategoryCount(Category category, int bookCount) { }
