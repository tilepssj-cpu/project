package kg.ecla.vetclinic;

import java.time.LocalDate;
import kg.ecla.vetclinic.db.Database;
import kg.ecla.vetclinic.db.OwnerDao;
import kg.ecla.vetclinic.db.PetDao;
import kg.ecla.vetclinic.db.VisitDao;
import kg.ecla.vetclinic.model.Owner;
import kg.ecla.vetclinic.model.Pet;
import kg.ecla.vetclinic.model.Visit;
import kg.ecla.vetclinic.model.VisitStatus;
import kg.ecla.vetclinic.security.Crypto;

/** Two owners, three pets and four visits, shared by several tests. */
final class TestData {

    final OwnerDao owners;
    final PetDao pets;
    final VisitDao visits;

    TestData(Database database, Crypto crypto) {
        owners = new OwnerDao(database, crypto);
        pets = new PetDao(database);
        visits = new VisitDao(database, crypto);
    }

    void fill() {
        owners.insert(new Owner(0, "Айгуль Осмонова", "+996 555 123 456", "Bishkek, Chuy 1"));
        owners.insert(new Owner(0, "John Smith", "+996 700 987 654", ""));
        long aigul = owners.search("айгуль").getFirst().id();
        long john = owners.search("john").getFirst().id();
        pets.insert(new Pet(0, aigul, "", "Мурка", "Cat", "", LocalDate.of(2020, 5, 1)));
        pets.insert(new Pet(0, aigul, "", "Rex", "Dog", "Labrador", null));
        pets.insert(new Pet(0, john, "", "Tom", "Cat", "Siamese", null));
        visit("Мурка", "2026-12-01", 1000, VisitStatus.DONE);
        visit("Tom", "2026-12-10", 2000, VisitStatus.DONE);
        visit("Rex", "2026-12-20", 500, VisitStatus.DONE);
        visit("Rex", "2026-12-28", 700, VisitStatus.PLANNED);
    }

    private void visit(String pet, String date, int cost, VisitStatus status) {
        long petId = pets.search(pet).getFirst().id();
        visits.insert(new Visit(0, petId, "", "", LocalDate.parse(date), "Checkup",
                "Otitis", "Ear drops", cost, status));
    }
}
