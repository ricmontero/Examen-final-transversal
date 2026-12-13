package cl.duoc.brumaaustral.dao;

import java.sql.SQLException;
import java.util.ArrayList;

public interface ICrudable<T> {
    boolean create(T t) throws SQLException;
    ArrayList<T> read() throws SQLException;
    boolean update(T t) throws SQLException;
    boolean delete(T t) throws SQLException;
}
