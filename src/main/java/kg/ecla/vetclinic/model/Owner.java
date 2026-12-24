package kg.ecla.vetclinic.model;

/** A client of the clinic. An id of 0 means "not saved yet". */
public record Owner(long id, String fullName, String phone, String address) {

    @Override
    public String toString() {
        return fullName;
    }
}
