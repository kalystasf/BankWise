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

## 1. Arsitektur Folder Proyek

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
## 2. Cara Instalasi & Menjalankan Aplikasi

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
