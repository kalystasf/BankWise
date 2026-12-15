# BankWise — Sistem Analitik Kampanye & Prediksi Deposito Berjangka

Aplikasi Web berbasis **Java OOP (MVC Clean Architecture)** menggunakan **Apache Tomcat 8.5 (`javax.servlet.*`)**, **MySQL/MariaDB (`bankwise_db`)**, serta **REST/JSON Backend API + JavaScript OOP (ES6 Classes)** di sisi Frontend.

Disusun oleh **Kelompok 7 — S1 Sains Data, Telkom University**:
1. **Muhammad Nurchasan Ibrahimovic** (103052400089)
2. **Nadhiara Nefti Paramita** (103052400015)
3. **Kalysta Safa Raina** (103052400056)
4. **Shaema Nadhifah Arrahmah** (103052430008)
5. **Virgie Arsepta** (103052300057)
6. **Salsabila Rizqiyah Anwar** (103052300120)

---

## 1. Pemetaan Kriteria Rubrik Penilaian PBO 2026 (Objective Scores: 30/30 Poin)

| Kode | Kriteria Rubrik | Poin | Implementasi Nyata pada Proyek BankWise |
| :--- | :--- | :---: | :--- |
| **E** | **Kelas dan Objek** | 1 | **36 Class Java** sesuai 100% dengan Class Diagram proposal (`model`, `dao`, `service`, `controller`, `util`, `exception`). |
| **F** | **Enkapsulasi** | 2 | Seluruh atribut `private`, validasi pada setter (`Customer.setAge()` menolak usia < 17 atau > 120, `PredictionRecord.setProbability()` menolak nilai di luar `0.0-1.0`), serta `User.password` **tanpa getter** `getPassword()`. |
| **G** | **Class Relationship (Assoc/Agg/Comp)** | 2 | **Asosiasi**: `Campaign` &harr; `MarketingStaff` (`createdBy`).<br>**Agregasi**: `Campaign` &loz;&mdash; `Customer` (`targetCustomers`), `CustomerSegment` &loz;&mdash; `Customer` (`members`).<br>**Komposisi**: `Campaign` &diams;&mdash; `PredictionRecord` & `CustomerSegment` (`ON DELETE CASCADE` di DB). |
| **H** | **Inheritance** | 2 | `Admin` & `MarketingStaff` mewarisi `User`; 7 Servlet Controller mewarisi `BaseController`; 5 custom exception mewarisi `AppException`. |
| **I** | **Abstract Class & Interface** | 2 | **Abstract Class**: `User`, `BaseController`.<br>**Interface**: `PredictionService`, `GenericDAO<T>`. |
| **J** | **Polymorphism** | 2 | **Overriding**: `User.getRole()`, `User.getAllowedFeatures()`, `PredictionService.predict()` (`RuleBasedPredictionService` vs `MLPredictionService`).<br>**Overloading**: `CustomerService.filterCustomers(String job)` & `filterCustomers(int minAge, int maxAge)`. |
| **K** | **Static & Collection** | 2 | **Static**: `DBConnection.getConnection()`, `MLPredictionService.getSharedInstance()`.<br>**Collection**: `List<Customer>`, `List<PredictionRecord>`, `List<CustomerSegment>`, `Set<String>`, `Map<String, Integer>`. |
| **L** | **Exceptions** | 1 | Custom checked exception hierarchy: `AppException`, `AuthenticationException`, `ValidationException`, `DatasetException`, `DatabaseException`, `ModelNotTrainedException`. |
| **M** | **Menggambar UML** | 1 | Class Diagram 36 class pada dokumen Proposal Bab 2.2 selaras 1-ke-1 dengan 36 file `.java` di `src/java`. |
| **N** | **Clean Architecture (MVC + DAO + Service)** | 5 | Pemisahan tegas antara **Model** (`model`), **Data Access** (`dao`), **Business Logic & ML** (`service`), **HTTP/API Controller** (`controller`), dan **View** (`web/*.jsp`). |
| **O** | **GUI (Web)** | 5 | Antarmuka Web responsif berbasis JSP + Modern Banking CSS + Role-Based Sidebar Navigation. |
| **P** | **JDBC / Database** | 3 | Koneksi MySQL `bankwise_db` menggunakan `PreparedStatement`, batch processing (`insertBatch`), dan transaksi (`commit`/`rollback`). |
| **Q** | **Backend APIs + Beda Bahasa (Front & Back)** | +2 | **Java Backend JSON API** (`/reports?action=apiSimulate`, `/models?action=apiEvaluation`, `/reports?action=apiCampaignSummary`) dikonsumsi secara asinkron oleh **JavaScript OOP Frontend** (`web/assets/js/bankwise-oop.js` menggunakan ES6 `class`, `extends`, encapsulation, dan polymorphism). |

---

## 2. Arsitektur Folder Proyek

```text
BankWise/
├── sql/
│   └── bankwise_db.sql              # Skema 7 tabel MySQL + akun seed Admin & Marketing
├── src/java/                        # Tepat 36 Class Java sesuai Class Diagram
│   ├── util/                        # DBConnection
│   ├── exception/                   # AppException + 5 subclass exception spesifik
│   ├── model/                       # User, Admin, MarketingStaff, Customer, Campaign, PredictionRecord, CustomerSegment
│   ├── dao/                         # GenericDAO<T>, UserDAO, CustomerDAO, CampaignDAO, PredictionRecordDAO
│   ├── service/                     # PredictionService, RuleBasedPredictionService, MLPredictionService,
│   │                                # EvaluationResult, UserService, DatasetService, CustomerService, CampaignService, ReportService
│   └── controller/                  # BaseController, AuthController, UserController, DatasetController,
│                                    # CustomerController, ModelController, CampaignController, ReportController
└── web/
    ├── assets/
    │   ├── css/style.css            # Stylesheet tema perbankan modern
    │   └── js/bankwise-oop.js       # Frontend Object-Oriented JavaScript (ES6 Classes + Fetch REST API)
    ├── WEB-INF/
    │   ├── web.xml                  # Konfigurasi Servlet 3.1 (Apache Tomcat 8.5)
    │   └── includes/                # header.jsp (navigasi dinamis sesuai role) & footer.jsp
    ├── kampanye/                    # daftar_kampanye.jsp, pilih_target.jsp, prediksi.jsp, segmentasi.jsp, catat_hasil.jsp
    └── *.jsp                        # login.jsp, dashboard.jsp, kelola_user.jsp, import_dataset.jsp,
                                     # data_nasabah.jsp, latih_model.jsp, evaluasi.jsp, laporan.jsp
```

---

## 3. Panduan 5 Kontribusi Utama Tiap Anggota (Untuk Rubrik Kolom R–T: `@3 poin = Maks 15 Poin`)

Pada rubrik penilaian, kolom **Contributions** menghitung **3 poin per butir kontribusi nyata (maksimal 5 butir = 15 poin)**. Berikut pemetaan 5 butir kontribusi teknis masing-masing anggota sesuai pembagian tugas pada Proposal Bab 3.1:

### 1) Shaema Nadhifah Arrahmah (Fitur 1–3)
1. Merancang abstract class `User` beserta inheritance `Admin` dan `MarketingStaff` dengan enkapsulasi penuh (`password` tanpa getter) dan otorisasi menu berbasis `getAllowedFeatures()`.
2. Mengimplementasikan fitur autentikasi Login, manajemen session, dan proteksi hak akses pada `AuthController`, `BaseController`, serta `UserService`.
3. Mengimplementasikan fitur Kelola Akun Pengguna (tambah & hapus akun Admin/Marketing Staff) beserta validasi `ValidationException` pada `UserController` dan `UserDAO`.
4. Mengembangkan parser CSV multi-delimiter (`;` / `,`) dan fitur pembersihan/normalisasi dataset (`loadCsv` & `cleanData`) pada `DatasetService`.
5. Mengimplementasikan penyimpanan dataset massal berbasis transaksi JDBC Batch (`CustomerDAO.insertBatch`) pada halaman Import Dataset (`DatasetController`).

### 2) Muhammad Nurchasan Ibrahimovic (Fitur 4–5)
1. Mengimplementasikan pembagian data latih (training) dan data uji (testing) secara deterministik tanpa tumpang tindih (`getTrainData` & `getTestData`) pada `DatasetService`.
2. Mengimplementasikan algoritma Machine Learning murni Java (*Class-Weighted Logistic Regression* dengan regularisasi L2, AdaGrad, Z-Score & One-Hot Encoding) pada `MLPredictionService`.
3. Mengimplementasikan kalibrasi decision threshold otomatis dan penanganan `ModelNotTrainedException` pada `MLPredictionService` serta `ModelController`.
4. Mengimplementasikan model pembanding `RuleBasedPredictionService` (`hitungSkor`) untuk baseline evaluasi performa prediksi.
5. Mengimplementasikan perhitungan Confusion Matrix (`TP, FP, TN, FN`), Accuracy, Precision, Recall, dan F1-Score pada `EvaluationResult`, `ReportService.compareModels()`, serta API grafik evaluasi (`evaluasi.jsp`).

### 3) Salsabila Rizqiyah Anwar (Fitur 7–8)
1. Merancang entitas `Campaign` dengan penerapan 3 relasi OOP sekaligus: asosiasi (`MarketingStaff`), agregasi (`List<Customer>`), dan komposisi (`PredictionRecord` & `CustomerSegment`).
2. Mengimplementasikan pembuatan kampanye pemasaran beserta validasi rentang periode tanggal pelaksanaan (`MarketingStaff.buatCampaign`, `Campaign.setPeriode`, `CampaignService.createCampaign`).
3. Mengimplementasikan persistensi kampanye dan relasi target nasabah (`campaign_targets`) pada `CampaignDAO` (`insert`, `findByStaff`, `saveTargets`).
4. Mengimplementasikan alur pemilihan nasabah target kampanye secara manual (checkbox) maupun berbasis saringan massal pada `CampaignController.selectTargets()` dan `pilih_target.jsp`.
5. Mengintegrasikan transisi status siklus hidup kampanye (`DRAFT` &rarr; `ACTIVE` &rarr; `COMPLETED`) antar-layer Model, Service, dan DAO.

### 4) Kalysta Safa Raina (Fitur 9–10)
1. Merancang kontrak interface `PredictionService` dan penerapan polimorfisme dynamic dispatch pada `CampaignService.setPredictionService()`.
2. Mengimplementasikan fitur pemilihan model prediksi dinamis (*Rule-Based* vs *Machine Learning*) berbasis session pada `CampaignController.selectModel()`.
3. Mengimplementasikan eksekusi prediksi minat deposito berjangka terhadap seluruh target kampanye (`CampaignService.runPrediction` & `prediksi.jsp`).
4. Merancang entitas `PredictionRecord` (validasi probabilitas `0.0–1.0`, penentuan `getPotentialLevel()`, serta penyimpanan batch lewat `PredictionRecordDAO.saveBatchByCampaign`).
5. Mengembangkan fitur tambahan **Simulasi Prediksi Nasabah Instan (What-If REST JSON API & JavaScript OOP)** untuk membandingkan skor *Rule-Based* vs *ML* secara real-time.

### 5) Nadhiara Nefti Paramita (Fitur 6 & 11)
1. Mengimplementasikan polimorfisme *Method Overloading* pada `CustomerService`: `filterCustomers(String job)` dan `filterCustomers(int minAge, int maxAge)`.
2. Mengimplementasikan pencarian `findById`, pembaruan data `updateCustomer`, serta paginasi daftar nasabah pada `CustomerController` dan `data_nasabah.jsp`.
3. Mengimplementasikan query filter terindeks (`findByJob`, `findByAgeRange`, `findDistinctJobs`) pada `CustomerDAO`.
4. Merancang class `CustomerSegment` dengan pembagian batas interval probabilitas presisi tanpa celah (`isInSegment`, `addMember`, `getSize`).
5. Mengimplementasikan pengelompokan otomatis nasabah ke segmen *Potensi Tinggi*, *Potensi Sedang*, dan *Potensi Rendah* pada `CampaignService.buildSegments()`, `CampaignDAO.saveSegments()`, dan `segmentasi.jsp`.

### 6) Virgie Arsepta (Fitur 12–13)
1. Mengimplementasikan pencatatan hasil aktual komunikasi nasabah (`actualOutcome` nullable `Boolean`) beserta evaluasi ketepatan `PredictionRecord.isCorrect()`.
2. Mengimplementasikan penyimpanan realisasi hasil kampanye secara satuan maupun batch pada `CampaignService.recordOutcome()`, `PredictionRecordDAO.updateActualOutcome()`, dan `catat_hasil.jsp`.
3. Mengimplementasikan perhitungan metrik tingkat konversi kampanye (`Campaign.getConversionRate()`) dan akurasi prediksi aktual (`ReportService.calculatePredictionAccuracy()`).
4. Mengimplementasikan generator ringkasan laporan terstruktur (`ReportService.generateCampaignReport()`) pada `ReportController` dan `laporan.jsp`.
5. Menyediakan endpoint JSON ringkasan efektivitas kampanye (`apiCampaignSummary` pada `ReportController`) untuk integrasi pelaporan lintas role Admin dan Marketing Staff.

---

## 4. Cara Instalasi & Menjalankan Aplikasi

1. **Persiapan Database MySQL (XAMPP)**:
   - Jalankan modul **MySQL** pada XAMPP Control Panel.
   - Eksekusi file skema [`sql/bankwise_db.sql`](sql/bankwise_db.sql) melalui phpMyAdmin atau CLI:
     ```sql
     SOURCE D:/BANKWISE/BankWise/sql/bankwise_db.sql;
     ```
2. **Konfigurasi NetBeans & Apache Tomcat 8.5**:
   - Buka proyek `BankWise` di Apache NetBeans (pastikan *Source/Binary Format* = **JDK 11** dan library **MySQL Connector/J** terdaftar di *Libraries*).
   - Klik **Clean and Build**, lalu klik **Run**.
3. **Akun Pengujian Bawaan**:
   - **Admin**: Username `admin` | Password `admin123`
   - **Marketing Staff**: Username `marketing` | Password `staff123`
