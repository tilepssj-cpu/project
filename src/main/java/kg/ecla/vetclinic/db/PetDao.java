package kg.ecla.vetclinic.db;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import kg.ecla.vetclinic.model.Pet;

/** SQL for the pets table. */
public final class PetDao {

    private final Database database;

    public PetDao(Database database) {
        this.database = database;
    }

    public List<Pet> findAll() {
        return search("");
    }

    /** Finds pets by a part of the pet name, breed or owner name. An empty query finds all. */
    public List<Pet> search(String query) {
        // instr() looks for plain text, so % and _ typed by the user have no special meaning.
        String sql = """
                SELECT p.id, p.owner_id, o.full_name AS owner_name, p.name, p.species, p.breed, p.birth_date
                FROM pets p
                JOIN owners o ON o.id = p.owner_id
                WHERE instr(lower_any(p.name || ' ' || p.breed || ' ' || o.full_name), ?) > 0
                ORDER BY lower_any(p.name)""";
        try (PreparedStatement statement = database.connection().prepareStatement(sql)) {
            statement.setString(1, query.strip().toLowerCase(Locale.ROOT));
            try (ResultSet rows = statement.executeQuery()) {
                List<Pet> pets = new ArrayList<>();
                while (rows.next()) {
                    pets.add(read(rows));
                }
                return pets;
            }
        } catch (SQLException e) {
            throw new DataException("Cannot read the pets", e);
        }
    }

    public int countByOwner(long ownerId) {
        try (PreparedStatement statement = database.connection()
                .prepareStatement("SELECT count(*) FROM pets WHERE owner_id = ?")) {
            statement.setLong(1, ownerId);
            try (ResultSet row = statement.executeQuery()) {
                return row.getInt(1);
            }
        } catch (SQLException e) {
            throw new DataException("Cannot count the pets", e);
        }
    }

    public void insert(Pet pet) {
        String sql = "INSERT INTO pets (owner_id, name, species, breed, birth_date) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement statement = database.connection().prepareStatement(sql)) {
            bind(statement, pet);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DataException("Cannot save the pet", e);
        }
    }

    public void update(Pet pet) {
        String sql = """
                UPDATE pets SET owner_id = ?, name = ?, species = ?, breed = ?, birth_date = ?
                WHERE id = ?""";
        try (PreparedStatement statement = database.connection().prepareStatement(sql)) {
            bind(statement, pet);
            statement.setLong(6, pet.id());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DataException("Cannot save the pet", e);
        }
    }

    /** The visits of this pet are deleted too (ON DELETE CASCADE). */
    public void delete(long id) {
        try (PreparedStatement statement = database.connection()
                .prepareStatement("DELETE FROM pets WHERE id = ?")) {
            statement.setLong(1, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DataException("Cannot delete the pet", e);
        }
    }

    private static Pet read(ResultSet row) throws SQLException {
        String birthDate = row.getString("birth_date");
        return new Pet(row.getLong("id"), row.getLong("owner_id"), row.getString("owner_name"),
                row.getString("name"), row.getString("species"), row.getString("breed"),
                birthDate == null ? null : LocalDate.parse(birthDate));
    }

    private static void bind(PreparedStatement statement, Pet pet) throws SQLException {
        statement.setLong(1, pet.ownerId());
        statement.setString(2, pet.name());
        statement.setString(3, pet.species());
        statement.setString(4, pet.breed());
        statement.setString(5, pet.birthDate() == null ? null : pet.birthDate().toString());
    }
}
