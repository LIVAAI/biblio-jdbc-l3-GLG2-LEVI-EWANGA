package sn.isi.biblio.service;

import java.util.List;
import sn.isi.biblio.dao.StatsDao;
import sn.isi.biblio.dao.StatsDaoImpl;
import sn.isi.biblio.model.StatRow;

/** Les statistiques sont calculées en SQL (StatsDao) ; ce service ne fait que les exposer. */
public class StatsService {

    private final StatsDao statsDao;

    public StatsService() {
        this(new StatsDaoImpl());
    }

    public StatsService(StatsDao statsDao) {
        this.statsDao = statsDao;
    }

    public List<StatRow> topBorrowedBooks(int limit) {
        return statsDao.topBorrowedBooks(limit);
    }

    public List<StatRow> loansByCategory() {
        return statsDao.loansByCategory();
    }

    public List<StatRow> topStudents(int limit) {
        return statsDao.topStudents(limit);
    }

    public double occupancyRate() {
        return statsDao.occupancyRate();
    }
}
