package repository;

import domain.Entity;
import util.Page;
import util.Pageable;
import util.Sort;

public interface PagingRepository<ID, E extends Entity<ID>> extends Repository<ID, E> {

    Page<E> findAllOnPage(Pageable pageable);

    Page<E> findAllOnPage(Pageable pageable, Sort sort);
}
