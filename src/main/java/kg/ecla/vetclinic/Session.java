package kg.ecla.vetclinic;

import kg.ecla.vetclinic.db.Database;
import kg.ecla.vetclinic.db.OwnerDao;
import kg.ecla.vetclinic.db.PetDao;
import kg.ecla.vetclinic.db.VisitDao;
import kg.ecla.vetclinic.security.Crypto;

/** Everything that exists only while the user is logged in. Closing it wipes the key. */
public final class Session implements AutoCloseable {

    private final String username;
    private final Crypto crypto;
    private final OwnerDao owners;
    private final PetDao pets;
    private final VisitDao visits;

    public Session(String username, Database database, Crypto crypto) {
        this.username = username;
        this.crypto = crypto;
        this.owners = new OwnerDao(database, crypto);
        this.pets = new PetDao(database);
        this.visits = new VisitDao(database, crypto);
    }

    public String username() {
        return username;
    }

    public OwnerDao owners() {
        return owners;
    }

    public PetDao pets() {
        return pets;
    }

    public VisitDao visits() {
        return visits;
    }

    @Override
    public void close() {
        crypto.close();
    }
}
