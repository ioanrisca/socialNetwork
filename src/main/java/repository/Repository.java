package repository;

import domain.Entity;

/**
 * Interfața CRUD pentru gestionarea entităților.
 * @param <ID> - tipul identificatorului entității
 * @param <E> - tipul entității (trebuie să extindă Entity)
 */
public interface Repository<ID, E extends Entity<ID>> {
    /**
     * Caută o entitate după ID.
     * @param id - ID-ul entității pe care o căutăm; nu poate fi null
     * @return entitatea găsită sau null dacă nu există nicio entitate cu ID-ul dat
     * @throws IllegalArgumentException dacă id-ul este null.
     */
    E findById(ID id);

    /**
     * Returnează toate entitățile salvate.
     * @return un obiect iterabil (ex: o listă sau o colecție) conținând toate entitățile
     */
    Iterable<E> findAll();

    /**
     * Salvează o entitate nouă.
     * @param entity - entitatea care trebuie salvată; nu poate fi null
     * @return null - dacă entitatea a fost salvată cu succes,
     *         sau entitatea - dacă există deja o altă entitate cu acest ID
     * @throws IllegalArgumentException dacă entitatea este null.
     * @throws domain.validators.ValidationException dacă entitatea nu este validă.
     */
    E save(E entity);

    /**
     * Actualizează o entitate existentă.
     * @param entity - entitatea cu datele actualizate; nu poate fi null
     * @return null - dacă entitatea a fost actualizată,
     *         sau entitatea - dacă nu există nicio entitate cu acest ID
     * @throws IllegalArgumentException dacă entitatea este null.
     * @throws domain.validators.ValidationException dacă entitatea nu este validă.
     */
    E update(E entity);

    /**
     * Șterge entitatea cu ID-ul specificat.
     * @param id - ID-ul entității care trebuie ștearsă; nu poate fi null
     * @return entitatea ștearsă sau null dacă nu există o entitate cu acest ID
     * @throws IllegalArgumentException dacă id-ul este null.
     */
    E delete(ID id);
}
