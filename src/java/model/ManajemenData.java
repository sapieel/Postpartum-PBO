package model;

import exception.PostpartumException;

/**
 * Interface sesuai class diagram: kontrak operasi data yang wajib dimiliki
 * LayananDukungan, KontenRelaksasi, KontenEdukasi, Konsultasi, DailyJournal, dan MoodCheckin.
 */
public interface ManajemenData {

    /** Menyimpan objek ke database. */
    boolean simpanData() throws PostpartumException;

    /** Menampilkan detail objek (ke console / log server). */
    void tampilkanDetail();

    /** Memperbarui data objek di database. */
    boolean perbaruiData() throws PostpartumException;
}
