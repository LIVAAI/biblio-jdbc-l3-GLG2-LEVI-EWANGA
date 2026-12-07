package sn.isi.biblio.dao;

import java.sql.Connection;
import java.util.List;
import java.util.Optional;
import sn.isi.biblio.model.Student;

public interface StudentDao extends GenericDao<Student, Integer> {
    Optional<Student> findById(Connection cnx, int id);
    Optional<Student> findByStudentNumber(String studentNumber);
    Optional<Student> findByEmail(String email);
    /** Recherche partielle par matricule, nom ou prénom. */
    List<Student> search(String keyword);
}
