package sn.isi.biblio.service;

import java.util.List;
import sn.isi.biblio.dao.LoanDao;
import sn.isi.biblio.dao.LoanDaoImpl;
import sn.isi.biblio.dao.StudentDao;
import sn.isi.biblio.dao.StudentDaoImpl;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Loan;
import sn.isi.biblio.model.Student;

public class StudentService {

    private final StudentDao studentDao;
    private final LoanDao loanDao;

    public StudentService() {
        this(new StudentDaoImpl(), new LoanDaoImpl());
    }

    public StudentService(StudentDao studentDao, LoanDao loanDao) {
        this.studentDao = studentDao;
        this.loanDao = loanDao;
    }

    public Student create(String number, String lastName, String firstName, String email,
                          String program, String level) {
        Student s = build(new Student(), number, lastName, firstName, email, program, level);
        checkUnique(s);
        try {
            return studentDao.save(s);
        } catch (DaoException e) {
            throw e.isConstraintViolation()
                    ? new BusinessRuleException("Matricule ou email déjà utilisé.") : e;
        }
    }

    public Student update(int id, String number, String lastName, String firstName, String email,
                          String program, String level) {
        Student s = build(get(id), number, lastName, firstName, email, program, level);
        checkUnique(s);
        try {
            studentDao.update(s);
        } catch (DaoException e) {
            throw e.isConstraintViolation()
                    ? new BusinessRuleException("Matricule ou email déjà utilisé.") : e;
        }
        return s;
    }

    /** Un étudiant qui a un historique d'emprunts ne peut pas être supprimé. */
    public void delete(int id) {
        Student s = get(id);
        int loans = loanDao.findByStudent(id).size();
        if (loans > 0) {
            throw new BusinessRuleException("Suppression refusée : " + s.getFullName()
                    + " a " + loans + " emprunt(s) dans l'historique.");
        }
        studentDao.deleteById(id);
    }

    public Student get(int id) {
        return studentDao.findById(id)
                .orElseThrow(() -> new BusinessRuleException("Étudiant introuvable (id " + id + ")."));
    }

    public List<Student> findAll() {
        return studentDao.findAll();
    }

    /** Recherche par matricule ou par nom (partielle, insensible à la casse). */
    public List<Student> search(String keyword) {
        return studentDao.search(Validation.requireText(keyword, "Le mot-clé", 100));
    }

    public List<Loan> history(int studentId) {
        get(studentId);
        return loanDao.findByStudent(studentId);
    }

    private Student build(Student s, String number, String lastName, String firstName, String email,
                          String program, String level) {
        s.setStudentNumber(Validation.requireText(number, "Le matricule", 20));
        s.setLastName(Validation.requireText(lastName, "Le nom", 100));
        s.setFirstName(Validation.requireText(firstName, "Le prénom", 100));
        s.setEmail(Validation.requireEmail(email));
        s.setProgram(Validation.optionalText(program, "La filière", 100));
        s.setLevel(Validation.requireLevel(level));
        return s;
    }

    private void checkUnique(Student s) {
        studentDao.findByStudentNumber(s.getStudentNumber()).ifPresent(other -> {
            if (other.getId() != s.getId()) {
                throw new BusinessRuleException("Le matricule " + s.getStudentNumber() + " est déjà utilisé.");
            }
        });
        studentDao.findByEmail(s.getEmail()).ifPresent(other -> {
            if (other.getId() != s.getId()) {
                throw new BusinessRuleException("L'email " + s.getEmail() + " est déjà utilisé.");
            }
        });
    }
}
