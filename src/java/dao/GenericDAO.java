package dao;

import exception.DatabaseException;
import java.util.List;

/**
 * Kontrak operasi dasar akses data (CRUD) untuk seluruh entitas BankWise.
 * Seluruh method melempar DatabaseException bila terjadi kesalahan pada database.
 *
 * @param <T> Tipe entitas model
 */
public interface GenericDAO<T> {

    void insert(T entity) throws DatabaseException;

    void update(T entity) throws DatabaseException;

    void delete(String id) throws DatabaseException;

    T findById(String id) throws DatabaseException;

    List<T> findAll() throws DatabaseException;
}
