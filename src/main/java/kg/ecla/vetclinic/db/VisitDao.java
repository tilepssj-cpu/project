package kg.ecla.vetclinic.db;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import kg.ecla.vetclinic.model.SpeciesTotal;
import kg.ecla.vetclinic.model.Visit;
import kg.ecla.vetclinic.model.VisitStatus;
import kg.ecla.vetclinic.security.Crypto;

/** SQL for the visits table and the report. Diagnosis and treatment are encrypted here. */
public final class VisitDao {

    private final Database database;
    private final Crypto crypto;

    public VisitDao(Database database, Crypto crypto) {
        this.database = database;
        this.crypto = crypto;
    }

    /**
     * Joins visits, pets and owners. The query matches the pet, the owner or the
     * reason; status and both dates may be null, which means "any".
     */
    public List<Visit> search(String query, VisitStatus status, LocalDate from, LocalDate to) {
        String sql = """
                SELECT v.id, v.pet_id, p.name AS pet_name, o.full_name AS owner_name, v.visit_date,
                       v.reason, v.diagnosis, v.treatment, v.cost, v.status
                FROM visits v
                JOIN pets p ON p.id = v.pet_id
                JOIN owners o ON o.id = p.owner_id
                WHERE instr(lower_any(p.name || ' ' || o.full_name || ' ' || v.reason), ?) > 0
                  AND v.status LIKE ?
                  AND v.visit_date BETWEEN ? AND ?
                ORDER BY v.visit_date DESC, v.id DESC""";
        try (PreparedStatement statement = database.connection().prepareStatement(sql)) {
            statement.setString(1, query.strip().toLowerCase(Locale.ROOT));
            statement.setString(2, status == null ? "%" : status.name());
            bindPeriod(statement, 3, from, to);
            try (ResultSet rows = statement.executeQuery()) {
                List<Visit> visits = new ArrayList<>();
                while (rows.next()) {
                    visits.add(read(rows));
                }
                return visits;
            }
        } catch (SQLException e) {
            throw new DataException("Cannot read the visits", e);
        }
    }

    /** Report: finished visits, income and average cost for every species in the period. */
    public List<SpeciesTotal> totalsBySpecies(LocalDate from, LocalDate to) {
        String sql = """
                SELECT p.species, count(*) AS visits, sum(v.cost) AS revenue, round(avg(v.cost)) AS average
                FROM visits v
                JOIN pets p ON p.id = v.pet_id
                WHERE v.status = 'DONE' AND v.visit_date BETWEEN ? AND ?
                GROUP BY p.species
                ORDER BY revenue DESC, p.species""";
        try (PreparedStatement statement = database.connection().prepareStatement(sql)) {
            bindPeriod(statement, 1, from, to);
            try (ResultSet rows = statement.executeQuery()) {
                List<SpeciesTotal> totals = new ArrayList<>();
                while (rows.next()) {
                    totals.add(new SpeciesTotal(rows.getString("species"), rows.getInt("visits"),
                            rows.getLong("revenue"), rows.getLong("average")));
                }
                return totals;
            }
        } catch (SQLException e) {
            throw new DataException("Cannot build the report", e);
        }
    }

    public int countByPet(long petId) {
        return count("SELECT count(*) FROM visits WHERE pet_id = ?", petId);
    }

    public int countByOwner(long ownerId) {
        return count("""
                SELECT count(*) FROM visits v
                JOIN pets p ON p.id = v.pet_id
                WHERE p.owner_id = ?""", ownerId);
    }

    public void insert(Visit visit) {
        String sql = """
                INSERT INTO visits (pet_id, visit_date, reason, diagnosis, treatment, cost, status)
                VALUES (?, ?, ?, ?, ?, ?, ?)""";
        try (PreparedStatement statement = database.connection().prepareStatement(sql)) {
            bind(statement, visit);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DataException("Cannot save the visit", e);
        }
    }

    public void update(Visit visit) {
        String sql = """
                UPDATE visits SET pet_id = ?, visit_date = ?, reason = ?, diagnosis = ?,
                                  treatment = ?, cost = ?, status = ?
                WHERE id = ?""";
        try (PreparedStatement statement = database.connection().prepareStatement(sql)) {
            bind(statement, visit);
            statement.setLong(8, visit.id());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DataException("Cannot save the visit", e);
        }
    }

    public void delete(long id) {
        try (PreparedStatement statement = database.connection()
                .prepareStatement("DELETE FROM visits WHERE id = ?")) {
            statement.setLong(1, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DataException("Cannot delete the visit", e);
        }
    }

    private int count(String sql, long id) {
        try (PreparedStatement statement = database.connection().prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet row = statement.executeQuery()) {
                return row.getInt(1);
            }
        } catch (SQLException e) {
            throw new DataException("Cannot count the visits", e);
        }
    }

    /** Dates are stored as YYYY-MM-DD, so comparing them as text gives the right order. */
    private static void bindPeriod(PreparedStatement statement, int index, LocalDate from, LocalDate to)
            throws SQLException {
        statement.setString(index, from == null ? "0000-01-01" : from.toString());
        statement.setString(index + 1, to == null ? "9999-12-31" : to.toString());
    }

    private Visit read(ResultSet row) throws SQLException {
        return new Visit(row.getLong("id"), row.getLong("pet_id"), row.getString("pet_name"),
                row.getString("owner_name"), LocalDate.parse(row.getString("visit_date")),
                row.getString("reason"), crypto.decrypt(row.getString("diagnosis")),
                crypto.decrypt(row.getString("treatment")), row.getInt("cost"),
                VisitStatus.valueOf(row.getString("status")));
    }

    private void bind(PreparedStatement statement, Visit visit) throws SQLException {
        statement.setLong(1, visit.petId());
        statement.setString(2, visit.date().toString());
        statement.setString(3, visit.reason());
        statement.setString(4, crypto.encrypt(visit.diagnosis()));
        statement.setString(5, crypto.encrypt(visit.treatment()));
        statement.setInt(6, visit.cost());
        statement.setString(7, visit.status().name());
    }
}
