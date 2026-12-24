package kg.ecla.vetclinic.model;

/** One line of the report: finished visits of one species. */
public record SpeciesTotal(String species, int visits, long revenue, long averageCost) {
}
