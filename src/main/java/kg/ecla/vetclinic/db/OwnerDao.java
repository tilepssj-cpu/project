package kg.ecla.vetclinic.db;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import kg.ecla.vetclinic.model.Owner;
import kg.ecla.vetclinic.security.Crypto;

/** SQL for the owners table. Phone and address are encrypted here and nowhere else. */
public final class OwnerDao {

    private final Database database;
    private final Crypto crypto;

    public OwnerDao(Database database, Crypto crypto) {
        this.database = database;
        this.crypto = crypto;
    }

    public List<Owner> findAll() {
        String sql = "SELECT id, full_name, phone, address FROM owners ORDER BY lower_any(full_name)";
        try (PreparedStatement statement = database.connection().prepareStatement(sql);
             ResultSet rows = statement.executeQuery()) {
            List<Owner> owners = new ArrayList<>();
            while (rows.next()) {
                owners.add(new Owner(rows.getLong("id"), rows.getString("full_name"),
                        crypto.decrypt(rows.getString("phone")),
                        crypto.decrypt(rows.getString("address"))));
            }
            return owners;
        } catch (SQLException e) {
            throw new DataException("Cannot read the owners", e);
        }
    }

    /**
     * Finds owners by a part of the name or phone. SQL cannot look inside an
     * encrypted phone, so the rows are decrypted first and compared in memory.
     */
    public List<Owner> search(String query) {
        String text = query.strip().toLowerCase(Locale.ROOT);
        String digits = text.replaceAll("[\\s()+-]", "");
        boolean looksLikePhone = digits.matches("\\d+");
        return findAll().stream()
                .filter(owner -> owner.fullName().toLowerCase(Locale.ROOT).contains(text)
                        || looksLikePhone && owner.phone().replaceAll("\\D", "").contains(digits))
                .toList();
    }

    public void insert(Owner owner) {
        String sql = "INSERT INTO owners (full_name, phone, address, created_at) VALUES (?, ?, ?, ?)";
        try (PreparedStatement statement = database.connection().prepareStatement(sql)) {
            bind(statement, owner);
            statement.setString(4, LocalDate.now().toString());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DataException("Cannot save the owner", e);
        }
    }

    public void update(Owner owner) {
        String sql = "UPDATE owners SET full_name = ?, phone = ?, address = ? WHERE id = ?";
        try (PreparedStatement statement = database.connection().prepareStatement(sql)) {
            bind(statement, owner);
            statement.setLong(4, owner.id());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DataException("Cannot save the owner", e);
        }
    }

    /** The pets and visits of this owner are deleted too (ON DELETE CASCADE). */
    public void delete(long id) {
        try (PreparedStatement statement = database.connection()
                .prepareStatement("DELETE FROM owners WHERE id = ?")) {
            statement.setLong(1, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DataException("Cannot delete the owner", e);
        }
    }

    private void bind(PreparedStatement statement, Owner owner) throws SQLException {
        statement.setString(1, owner.fullName());
        statement.setString(2, crypto.encrypt(owner.phone()));
        statement.setString(3, crypto.encrypt(owner.address()));
    }
}
