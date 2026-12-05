# Aplikasi Laundry (Java Swing + MySQL)

Proyek topik **Laundry** yang memenuhi semua komponen wajib.

## Cara menjalankan

1. **Siapkan database**: nyalakan MySQL (XAMPP / MySQL Server), lalu import `sql/schema.sql`
   (phpMyAdmin → Import, atau `mysql -u root -p < sql/schema.sql`).
2. **Cek koneksi** di `src/main/java/laundry/config/Koneksi.java`
   (default: user `root`, password kosong, port 3306). Ubah kalau berbeda.
3. **Jalankan**:
   - Maven: `mvn compile exec:java` (driver MySQL diunduh otomatis), atau
   - IDE (NetBeans / IntelliJ / Eclipse): buka sebagai project Maven, jalankan `laundry.Main`.
     Kalau tanpa Maven, tambahkan `mysql-connector-j-8.x.jar` ke library project.

> **Database:** cukup import `sql/schema.sql` (satu file). Database lama akan direset, jadi data contoh lama hilang dan diganti yang baru.

## Akun login

| Peran   | Username  | Password    | Menu yang tampil                                  |
|---------|-----------|-------------|---------------------------------------------------|
| Admin   | `admin`   | `admin123`  | Transaksi, Pelanggan, Layanan, Pewangi, Laporan   |
| Petugas | `petugas` | `petugas123`| Transaksi, Pelanggan                              |

## Pemetaan ke komponen wajib

| Syarat | Dipenuhi di mana |
|---|---|
| **2 peran pengguna** dengan login | `UserDAO.login`, `LoginFrame`; menu dibedakan di `MainFrame` (Admin 5 menu, Petugas 2 menu) |
| **3 master data** CRUD lengkap | **Pelanggan** (`PelangganPanel`/`PelangganDAO`), **Layanan** (`LayananPanel`/`LayananDAO`), **Pewangi** (`PewangiPanel`/`PewangiDAO`). Tambah, ubah, hapus, cari ada di `MasterPanel` |
| **1 transaksi master-detail** | `TransaksiPanel` + `TransaksiDAO.simpan`: 1 header (`transaksi`: pelanggan, layanan kiloan + total berat, pewangi) + banyak baris `detail_transaksi` (rincian pakaian kiloan = catatan Rp0, dan item satuan seperti bedcover/jas = dihitung per pcs) disimpan dalam satu transaksi database (commit/rollback) |
| **Hierarki class** (1 abstract + 3 subclass, hasil beda) | `Layanan` (abstract) → `LayananKiloan` (diskon 10% ≥ 10 kg), `LayananSatuan` (per pcs), `LayananExpress` (tarif ×1,5); method `hitungHarga()` |
| **1 interface buatan sendiri** | `Crudable<T>` di paket `dao`, diimplementasikan `PelangganDAO`, `LayananDAO`, `PewangiDAO` |
| **2 aturan bisnis + custom exception** | `StokTidakCukupException` (stok pewangi harus cukup) dan `TransaksiKosongException` (transaksi minimal 1 baris rincian atau item satuan). Tambahan: `DataTerpakaiException`, `PeriodeTidakValidException`, `LoginGagalException`. Semua turunan `LaundryException`, ditangkap di UI dan ditampilkan ke pengguna |
| **1 laporan filter periode** | `LaporanPanel` + `LaporanDAO`: pilih tanggal awal–akhir, hasil berupa daftar transaksi, rekap pendapatan per layanan (GROUP BY), dan total |
| **6 tabel relasional** (PK + FK, termasuk users) | `users`, `pelanggan`, `layanan`, `pewangi`, `transaksi`, `detail_transaksi` (lihat `sql/schema.sql`) |

## Relasi tabel

```
users ──< transaksi >── pelanggan
             │  ├──────── layanan
             │  └──────── pewangi (opsional)
             └──< detail_transaksi (rincian pakaian / item satuan)
                        └──── layanan (khusus item satuan)
```

## Struktur folder

```
sql/schema.sql                      skema + data awal
src/main/java/laundry/
  Main.java                         titik masuk
  config/Koneksi.java               koneksi JDBC
  model/                            Layanan (abstract) + 3 subclass, Transaksi, dll.
  dao/                              Crudable (interface) + DAO per tabel
  exception/                        custom exception
  ui/                               layar Swing
  util/                             hash password, format rupiah
```

## Alur uji cepat

1. Login `petugas` → hanya ada menu Transaksi dan Pelanggan.
2. Buat transaksi: pilih pelanggan, layanan kiloan dan total berat (sekali saja untuk semua pakaian campur), tambah baris dari satu dropdown Item (pilih "Kiloan - Kaos/Kemeja/Celana/..." = catatan Rp0, atau "Satuan - Cuci Jas/Bedcover/..." = dihitung per pcs) → Simpan → muncul nota.
3. Coba simpan tanpa rincian apa pun → muncul pesan `TransaksiKosongException`.
4. Admin: ubah stok pewangi jadi 1, buat 2 transaksi dengan pewangi itu → `StokTidakCukupException`, data tidak tersimpan sama sekali (rollback).
5. Admin: coba hapus layanan yang sudah dipakai → `DataTerpakaiException`.
6. Menu Laporan: atur periode, klik Tampilkan.
