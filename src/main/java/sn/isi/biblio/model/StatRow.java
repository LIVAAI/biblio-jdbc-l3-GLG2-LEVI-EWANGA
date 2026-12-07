package sn.isi.biblio.model;

public record StatRow(String label, int total) {
    @Override
    public String toString() {
        return label + " : " + total;
    }
}
