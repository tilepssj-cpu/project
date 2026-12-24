package kg.ecla.vetclinic.model;

import java.time.LocalDate;

/** An animal. ownerName comes from a JOIN; birthDate is null when it is unknown. */
public record Pet(long id, long ownerId, String ownerName, String name,
                  String species, String breed, LocalDate birthDate) {

    @Override
    public String toString() {
        return name + " (" + ownerName + ")";
    }
}
