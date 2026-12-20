package com.binasapa.app.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.binasapa.app.model.CatatanSesi;
import com.binasapa.app.model.Klien;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "binasapa.db";
    public static final int DATABASE_VERSION = 1;

    public static final String TABLE_KLIEN = "tb_klien";
    public static final String COL_KODE_KLIEN = "kode_klien";
    public static final String COL_INISIAL = "inisial";
    public static final String COL_USIA = "usia";
    public static final String COL_KATEGORI_TRAUMA = "kategori_trauma";
    public static final String COL_SKOR_TRAUMA_AWAL = "skor_trauma_awal";
    public static final String COL_SKOR_PEMULIHAN = "skor_pemulihan";
    public static final String COL_LEVEL_TERAPI = "level_terapi";
    public static final String COL_STATUS_SESI = "status_sesi";

    public static final String TABLE_RIWAYAT_TERAPI = "tb_riwayat_terapi";
    public static final String COL_ID_LOG = "id_log";
    public static final String COL_RIWAYAT_KODE_KLIEN = "kode_klien";
    public static final String COL_KODE_MODUL = "kode_modul";
    public static final String COL_SKOR_DIDAPAT = "skor_didapat";
    public static final String COL_SKOR_SEBELUMNYA = "skor_pemulihan_sebelumnya";
    public static final String COL_KETERANGAN_AKSI = "keterangan_aksi";

    private static final String SQL_CREATE_TABLE_KLIEN =
            "CREATE TABLE " + TABLE_KLIEN + " ("
                    + COL_KODE_KLIEN + " TEXT PRIMARY KEY, "
                    + COL_INISIAL + " TEXT NOT NULL, "
                    + COL_USIA + " INTEGER NOT NULL, "
                    + COL_KATEGORI_TRAUMA + " TEXT NOT NULL, "
                    + COL_SKOR_TRAUMA_AWAL + " INTEGER NOT NULL, "
                    + COL_SKOR_PEMULIHAN + " REAL NOT NULL, "
                    + COL_LEVEL_TERAPI + " INTEGER NOT NULL, "
                    + COL_STATUS_SESI + " TEXT NOT NULL"
                    + ")";

    private static final String SQL_CREATE_TABLE_RIWAYAT =
            "CREATE TABLE " + TABLE_RIWAYAT_TERAPI + " ("
                    + COL_ID_LOG + " TEXT PRIMARY KEY, "
                    + COL_RIWAYAT_KODE_KLIEN + " TEXT NOT NULL, "
                    + COL_KODE_MODUL + " TEXT NOT NULL, "
                    + COL_SKOR_DIDAPAT + " REAL NOT NULL, "
                    + COL_SKOR_SEBELUMNYA + " REAL NOT NULL, "
                    + COL_KETERANGAN_AKSI + " TEXT NOT NULL, "
                    + "FOREIGN KEY(" + COL_RIWAYAT_KODE_KLIEN + ") REFERENCES "
                    + TABLE_KLIEN + "(" + COL_KODE_KLIEN + ")"
                    + ")";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(SQL_CREATE_TABLE_KLIEN);
        db.execSQL(SQL_CREATE_TABLE_RIWAYAT);
        seedDataKlienAwal(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RIWAYAT_TERAPI);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_KLIEN);
        onCreate(db);
    }

    private void seedDataKlienAwal(SQLiteDatabase db) {
        Klien[] dataAwal = new Klien[]{
                new Klien("KLN-105", "AR", 19, "Perundungan Verbal", 78, 42.0, 2, "Aktif"),
                new Klien("KLN-112", "SN", 20, "Cyberbullying", 85, 30.0, 1, "Menunggu Antrean"),
                new Klien("KLN-101", "MF", 18, "Kecemasan Sosial", 65, 68.0, 3, "Selesai Evaluasi"),
                new Klien("KLN-118", "DP", 21, "Perundungan Fisik", 90, 25.0, 1, "Prioritas Tinggi"),
                new Klien("KLN-108", "RA", 19, "Pengucilan Sosial", 72, 55.0, 2, "Aktif"),
                new Klien("KLN-115", "NH", 20, "Cyberbullying", 80, 48.0, 2, "Aktif"),
                new Klien("KLN-103", "ZK", 18, "Perundungan Verbal", 60, 75.0, 4, "Selesai Evaluasi"),
                new Klien("KLN-120", "FA", 22, "Kecemasan Sosial", 88, 35.0, 1, "Menunggu Antrean"),
                new Klien("KLN-106", "IM", 19, "Pengucilan Sosial", 70, 58.0, 3, "Aktif"),
                new Klien("KLN-114", "TA", 21, "Perundungan Verbal", 76, 50.0, 2, "Aktif"),
                new Klien("KLN-102", "HR", 18, "Kecemasan Sosial", 62, 80.0, 4, "Mandiri"),
                new Klien("KLN-119", "LA", 20, "Cyberbullying", 92, 22.0, 1, "Prioritas Tinggi"),
                new Klien("KLN-109", "BW", 19, "Perundungan Fisik", 84, 40.0, 2, "Aktif"),
                new Klien("KLN-111", "YS", 20, "Pengucilan Sosial", 68, 62.0, 3, "Aktif"),
                new Klien("KLN-104", "DN", 18, "Perundungan Verbal", 58, 82.0, 5, "Mandiri"),
                new Klien("KLN-116", "RK", 21, "Kecemasan Sosial", 79, 45.0, 2, "Menunggu Antrean"),
                new Klien("KLN-107", "AP", 19, "Cyberbullying", 74, 52.0, 3, "Aktif"),
                new Klien("KLN-113", "MZ", 20, "Perundungan Verbal", 81, 38.0, 2, "Menunggu Antrean"),
                new Klien("KLN-110", "SA", 19, "Pengucilan Sosial", 66, 66.0, 3, "Aktif"),
                new Klien("KLN-117", "EL", 22, "Perundungan Fisik", 86, 33.0, 1, "Menunggu Antrean")
        };

        db.beginTransaction();
        try {
            for (Klien klien : dataAwal) {
                ContentValues values = buatContentValuesKlien(klien);
                db.insert(TABLE_KLIEN, null, values);
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    private ContentValues buatContentValuesKlien(Klien klien) {
        ContentValues values = new ContentValues();
        values.put(COL_KODE_KLIEN, klien.getKodeKlien());
        values.put(COL_INISIAL, klien.getInisial());
        values.put(COL_USIA, klien.getUsia());
        values.put(COL_KATEGORI_TRAUMA, klien.getKategoriTrauma());
        values.put(COL_SKOR_TRAUMA_AWAL, klien.getSkorTraumaAwal());
        values.put(COL_SKOR_PEMULIHAN, klien.getSkorPemulihan());
        values.put(COL_LEVEL_TERAPI, klien.getLevelTerapi());
        values.put(COL_STATUS_SESI, klien.getStatusSesi());
        return values;
    }

    public boolean tambahKlien(Klien klien) {
        if (klien == null || klien.getKodeKlien() == null || klien.getKodeKlien().trim().isEmpty()) {
            return false;
        }
        SQLiteDatabase db = null;
        try {
            db = getWritableDatabase();
            long hasil = db.insert(TABLE_KLIEN, null, buatContentValuesKlien(klien));
            return hasil != -1;
        } finally {
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
    }

    public ArrayList<Klien> getAllKlien() {
        ArrayList<Klien> daftarKlien = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = getReadableDatabase();
            cursor = db.query(
                    TABLE_KLIEN,
                    null,
                    null,
                    null,
                    null,
                    null,
                    COL_KODE_KLIEN + " ASC"
            );

            if (cursor != null && cursor.moveToFirst()) {
                int idxKode = cursor.getColumnIndexOrThrow(COL_KODE_KLIEN);
                int idxInisial = cursor.getColumnIndexOrThrow(COL_INISIAL);
                int idxUsia = cursor.getColumnIndexOrThrow(COL_USIA);
                int idxTrauma = cursor.getColumnIndexOrThrow(COL_KATEGORI_TRAUMA);
                int idxSkorAwal = cursor.getColumnIndexOrThrow(COL_SKOR_TRAUMA_AWAL);
                int idxSkorPemulihan = cursor.getColumnIndexOrThrow(COL_SKOR_PEMULIHAN);
                int idxLevel = cursor.getColumnIndexOrThrow(COL_LEVEL_TERAPI);
                int idxStatus = cursor.getColumnIndexOrThrow(COL_STATUS_SESI);

                do {
                    Klien klien = new Klien(
                            cursor.getString(idxKode),
                            cursor.getString(idxInisial),
                            cursor.getInt(idxUsia),
                            cursor.getString(idxTrauma),
                            cursor.getInt(idxSkorAwal),
                            cursor.getDouble(idxSkorPemulihan),
                            cursor.getInt(idxLevel),
                            cursor.getString(idxStatus)
                    );
                    daftarKlien.add(klien);
                } while (cursor.moveToNext());
            }
        } finally {
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
        return daftarKlien;
    }

    public void updateSkorKlien(String kodeKlien, double skorBaru, int levelBaru, String statusBaru) {
        if (kodeKlien == null || kodeKlien.trim().isEmpty()) {
            return;
        }
        double skorValid = Math.max(0.0, Math.min(100.0, skorBaru));
        int levelValid = Math.max(1, Math.min(5, levelBaru));

        SQLiteDatabase db = null;
        try {
            db = getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put(COL_SKOR_PEMULIHAN, skorValid);
            values.put(COL_LEVEL_TERAPI, levelValid);
            if (statusBaru != null && !statusBaru.trim().isEmpty()) {
                values.put(COL_STATUS_SESI, statusBaru.trim());
            }

            db.update(
                    TABLE_KLIEN,
                    values,
                    COL_KODE_KLIEN + " = ?",
                    new String[]{kodeKlien.trim()}
            );
        } finally {
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
    }

    public void tambahRiwayatTerapi(CatatanSesi catatan) {
        if (catatan == null || catatan.getIdLog() == null || catatan.getIdLog().trim().isEmpty()) {
            return;
        }
        SQLiteDatabase db = null;
        try {
            db = getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put(COL_ID_LOG, catatan.getIdLog().trim());
            values.put(COL_RIWAYAT_KODE_KLIEN, catatan.getKodeKlien());
            values.put(COL_KODE_MODUL, catatan.getKodeModul());
            values.put(COL_SKOR_DIDAPAT, catatan.getSkorDidapat());
            values.put(COL_SKOR_SEBELUMNYA, catatan.getSkorPemulihanSebelumnya());
            values.put(COL_KETERANGAN_AKSI, catatan.getKeteranganAksi());

            db.insertWithOnConflict(
                    TABLE_RIWAYAT_TERAPI,
                    null,
                    values,
                    SQLiteDatabase.CONFLICT_REPLACE
            );
        } finally {
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
    }

    public void hapusRiwayatTerakhir(String idLog) {
        if (idLog == null || idLog.trim().isEmpty()) {
            return;
        }
        SQLiteDatabase db = null;
        try {
            db = getWritableDatabase();
            db.delete(
                    TABLE_RIWAYAT_TERAPI,
                    COL_ID_LOG + " = ?",
                    new String[]{idLog.trim()}
            );
        } finally {
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
    }

    public ArrayList<CatatanSesi> getAllRiwayatTerapi() {
        ArrayList<CatatanSesi> daftarRiwayat = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = getReadableDatabase();
            cursor = db.query(
                    TABLE_RIWAYAT_TERAPI,
                    null,
                    null,
                    null,
                    null,
                    null,
                    "rowid ASC"
            );

            if (cursor != null && cursor.moveToFirst()) {
                int idxIdLog = cursor.getColumnIndexOrThrow(COL_ID_LOG);
                int idxKodeKlien = cursor.getColumnIndexOrThrow(COL_RIWAYAT_KODE_KLIEN);
                int idxKodeModul = cursor.getColumnIndexOrThrow(COL_KODE_MODUL);
                int idxSkorDidapat = cursor.getColumnIndexOrThrow(COL_SKOR_DIDAPAT);
                int idxSkorSebelum = cursor.getColumnIndexOrThrow(COL_SKOR_SEBELUMNYA);
                int idxKeterangan = cursor.getColumnIndexOrThrow(COL_KETERANGAN_AKSI);

                do {
                    CatatanSesi catatan = new CatatanSesi(
                            cursor.getString(idxIdLog),
                            cursor.getString(idxKodeKlien),
                            cursor.getString(idxKodeModul),
                            cursor.getDouble(idxSkorDidapat),
                            cursor.getDouble(idxSkorSebelum),
                            cursor.getString(idxKeterangan)
                    );
                    daftarRiwayat.add(catatan);
                } while (cursor.moveToNext());
            }
        } finally {
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
        return daftarRiwayat;
    }
}