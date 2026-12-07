package sn.isi.biblio.dao;

import java.util.List;
import sn.isi.biblio.model.StatRow;

public interface StatsDao {
    List<StatRow> topBorrowedBooks(int limit);
    List<StatRow> loansByCategory();
    List<StatRow> topStudents(int limit);
    double occupancyRate();
}
