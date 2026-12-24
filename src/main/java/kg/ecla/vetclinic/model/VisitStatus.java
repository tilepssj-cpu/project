package kg.ecla.vetclinic.model;

/** The constant names are stored in the database, the labels are shown to the user. */
public enum VisitStatus {
    PLANNED("Planned"),
    DONE("Done"),
    CANCELLED("Cancelled");

    private final String label;

    VisitStatus(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
