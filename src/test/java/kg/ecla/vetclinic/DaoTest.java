package kg.ecla.vetclinic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import kg.ecla.vetclinic.db.Database;
import kg.ecla.vetclinic.model.Owner;
import kg.ecla.vetclinic.model.Pet;
import kg.ecla.vetclinic.model.SpeciesTotal;
import kg.ecla.vetclinic.model.Visit;
import kg.ecla.vetclinic.model.VisitStatus;
import kg.ecla.vetclinic.security.Crypto;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DaoTest {

    @TempDir
    Path folder;

    private Database database;
    private TestData data;

    @BeforeEach
    void openDatabase() {
        database = Database.open(folder.resolve("test.db"));
        data = new TestData(database, new Crypto("password1".toCharArray(), new byte[16]));
        data.fill();
    }

    @AfterEach
    void closeDatabase() {
        database.close();
    }

    @Test
    void ownerCanBeChangedAndDeleted() {
        Owner john = data.owners.search("john").getFirst();
        data.owners.update(new Owner(john.id(), "John Brown", "+996 700 000 000", "Osh"));
        Owner saved = data.owners.search("brown").getFirst();
        assertEquals(new Owner(john.id(), "John Brown", "+996 700 000 000", "Osh"), saved);

        data.owners.delete(john.id());
        assertEquals(1, data.owners.findAll().size());
    }

    @Test
    void ownersAreFoundByNameInAnyCaseAndByPhone() {
        assertEquals("Айгуль Осмонова", data.owners.search("ОСМОН").getFirst().fullName());
        assertEquals("John Smith", data.owners.search("700 98").getFirst().fullName());
        assertTrue(data.owners.search("nobody").isEmpty());
    }

    @Test
    void petsAreFoundByNameBreedAndOwner() {
        assertEquals(List.of("Мурка"), petNames("мурК"));
        assertEquals(List.of("Rex"), petNames("labr"));
        assertEquals(List.of("Tom"), petNames("smith"));
        assertTrue(petNames("%").isEmpty());
        assertTrue(petNames("' OR 1=1 --").isEmpty());
    }

    @Test
    void petCanBeChangedAndDeleted() {
        Pet tom = data.pets.search("tom").getFirst();
        data.pets.update(new Pet(tom.id(), tom.ownerId(), "", "Tommy", "Cat", "", LocalDate.of(2021, 1, 2)));
        Pet saved = data.pets.search("tommy").getFirst();
        assertEquals(LocalDate.of(2021, 1, 2), saved.birthDate());

        data.pets.delete(tom.id());
        assertEquals(2, data.pets.findAll().size());
    }

    @Test
    void deletingAnOwnerDeletesPetsAndVisits() {
        Owner aigul = data.owners.search("айгуль").getFirst();
        assertEquals(2, data.pets.countByOwner(aigul.id()));
        assertEquals(3, data.visits.countByOwner(aigul.id()));

        data.owners.delete(aigul.id());
        assertEquals(List.of("Tom"), petNames(""));
        assertEquals(1, allVisits().size());
    }

    @Test
    void visitsAreJoinedWithPetAndOwner() {
        Visit first = allVisits().getFirst();
        assertEquals("Rex", first.petName());
        assertEquals("Айгуль Осмонова", first.ownerName());
        assertEquals("Otitis", first.diagnosis());
        assertEquals("Ear drops", first.treatment());
    }

    @Test
    void visitsAreFilteredByTextStatusAndDate() {
        assertEquals(2, data.visits.search("rex", null, null, null).size());
        assertEquals(1, data.visits.search("", VisitStatus.PLANNED, null, null).size());
        LocalDate day = LocalDate.of(2026, 12, 10);
        assertEquals("Tom", data.visits.search("", null, day, day).getFirst().petName());
    }

    @Test
    void visitCanBeChangedAndDeleted() {
        Visit visit = data.visits.search("", VisitStatus.PLANNED, null, null).getFirst();
        data.visits.update(new Visit(visit.id(), visit.petId(), "", "", visit.date(), "Vaccination",
                "Healthy", "Vaccine", 900, VisitStatus.CANCELLED));
        Visit saved = data.visits.search("vaccination", VisitStatus.CANCELLED, null, null).getFirst();
        assertEquals("Healthy", saved.diagnosis());
        assertEquals(900, saved.cost());

        data.visits.delete(visit.id());
        assertEquals(3, allVisits().size());
    }

    @Test
    void reportCountsOnlyFinishedVisits() {
        assertEquals(List.of(new SpeciesTotal("Cat", 2, 3000, 1500), new SpeciesTotal("Dog", 1, 500, 500)),
                data.visits.totalsBySpecies(null, null));
        assertEquals(List.of(new SpeciesTotal("Cat", 1, 2000, 2000)),
                data.visits.totalsBySpecies(LocalDate.of(2026, 12, 5), LocalDate.of(2026, 12, 15)));
    }

    @Test
    void databaseFileHasNoReadableSecrets() throws Exception {
        String file = new String(Files.readAllBytes(database.file()), StandardCharsets.UTF_8);
        assertTrue(file.contains("John Smith"));
        for (String secret : List.of("987 654", "Chuy", "Otitis", "Ear drops")) {
            assertFalse(file.contains(secret), secret);
        }
    }

    private List<Visit> allVisits() {
        return data.visits.search("", null, null, null);
    }

    private List<String> petNames(String query) {
        return data.pets.search(query).stream().map(Pet::name).toList();
    }
}
