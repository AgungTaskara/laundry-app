package laundry.dao;

import java.sql.SQLException;
import java.util.List;

import laundry.exception.LaundryException;

/**
 * INTERFACE BUATAN SENDIRI.
 * Kontrak CRUD untuk semua master data; diimplementasikan oleh
 * PelangganDAO, LayananDAO, dan PewangiDAO.
 */
public interface Crudable<T> {

    void tambah(T data) throws SQLException, LaundryException;

    void ubah(T data) throws SQLException, LaundryException;

    void hapus(T data) throws SQLException, LaundryException;

    /** Cari berdasarkan kata kunci; kata kunci kosong = tampilkan semua. */
    List<T> cari(String kataKunci) throws SQLException; 
}
