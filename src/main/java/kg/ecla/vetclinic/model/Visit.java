package kg.ecla.vetclinic.model;

import java.time.LocalDate;

/** A visit to the vet. petName and ownerName come from a JOIN; the cost is in whole som. */
public record Visit(long id, long petId, String petName, String ownerName, LocalDate date,
                    String reason, String diagnosis, String treatment, int cost, VisitStatus status) {
}
