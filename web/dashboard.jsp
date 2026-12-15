<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="java.util.Locale"%>
<%@page import="model.Campaign"%>
<%
    request.setAttribute("activeNav", "dashboard");
    request.setAttribute("pageTitle", "Dashboard Utama");
    request.setAttribute("pageSubtitle", "Ringkasan analitik nasabah, kesiapan model, dan aktivitas kampanye pemasaran");
%>
<%@include file="/WEB-INF/includes/header.jsp"%>
<%
    Integer totalCustObj = (Integer) request.getAttribute("totalCustomers");
    int totalCustomers = totalCustObj != null ? totalCustObj : 0;
    Integer subCustObj = (Integer) request.getAttribute("subscribedCustomers");
    int subscribedCustomers = subCustObj != null ? subCustObj : 0;
    Integer totalCampObj = (Integer) request.getAttribute("totalCampaigns");
    int totalCampaigns = totalCampObj != null ? totalCampObj : 0;
    Boolean mlTrainedObj = (Boolean) request.getAttribute("mlTrained");
    boolean mlTrained = mlTrainedObj != null && mlTrainedObj;
    Integer totalUsersObj = (Integer) request.getAttribute("totalUsers");
    @SuppressWarnings("unchecked")
    List<Campaign> recentCampaigns = (List<Campaign>) request.getAttribute("recentCampaigns");
    double histSubRate = totalCustomers == 0 ? 0.0 : (subscribedCustomers * 100.0 / totalCustomers);
%>

<div class="stats-grid">
    <div class="stat-card">
        <div class="stat-label">Total Data Nasabah</div>
        <div class="stat-value"><%= totalCustomers %></div>
        <div class="stat-note">Histori deposito: <%= String.format(Locale.US, "%.1f%%", histSubRate) %> (<%= subscribedCustomers %> nasabah)</div>
    </div>

    <div class="stat-card">
        <div class="stat-label">Total Kampanye</div>
        <div class="stat-value"><%= totalCampaigns %></div>
        <div class="stat-note">Kampanye pemasaran terdaftar</div>
    </div>

    <div class="stat-card">
        <div class="stat-label">Status Model ML</div>
        <div class="stat-value" style="font-size:1.35rem; margin-top:0.55rem;">
            <% if (mlTrained) { %>
                <span class="badge badge-high" style="font-size:0.9rem; padding:0.35rem 0.85rem;">SIAP DIGUNAKAN</span>
            <% } else { %>
                <span class="badge badge-warning" style="font-size:0.9rem; padding:0.35rem 0.85rem;">BELUM DILATIH</span>
            <% } %>
        </div>
        <div class="stat-note">Rule-Based Baseline selalu siap</div>
    </div>

    <% if (totalUsersObj != null) { %>
    <div class="stat-card">
        <div class="stat-label">Akun Pengguna</div>
        <div class="stat-value"><%= totalUsersObj %></div>
        <div class="stat-note">Admin &amp; Marketing Staff aktif</div>
    </div>
    <% } %>
</div>

<div class="grid-2">
    <div class="card">
        <div class="card-header">
            <div class="card-title">Akses Cepat Sesuai Role (<%= esc(navUser.getRole()) %>)</div>
        </div>
        <p style="font-size:0.9rem; color:#475569; margin-bottom:1rem;">
            Selamat datang, <strong><%= esc(navUser.getNamaLengkap()) %></strong>. Berikut fitur yang diizinkan untuk akun Anda:
        </p>
        <div style="display:flex; flex-wrap:wrap; gap:0.65rem;">
            <% if (navUser.hasAccess(User.FEATURE_IMPORT_DATASET)) { %>
                <a href="<%= ctx %>/dataset" class="btn btn-primary">1. Import Dataset CSV</a>
            <% } %>
            <% if (navUser.hasAccess(User.FEATURE_TRAIN_MODEL)) { %>
                <a href="<%= ctx %>/models?page=latih" class="btn btn-success">2. Latih Model ML</a>
                <a href="<%= ctx %>/models?page=evaluasi" class="btn btn-outline">3. Evaluasi Model</a>
            <% } %>
            <% if (navUser.hasAccess(User.FEATURE_MANAGE_USERS)) { %>
                <a href="<%= ctx %>/users" class="btn btn-outline">Kelola Pengguna</a>
            <% } %>
            <% if (navUser.hasAccess(User.FEATURE_CREATE_CAMPAIGN)) { %>
                <a href="<%= ctx %>/campaigns" class="btn btn-primary">Kelola Kampanye &amp; Prediksi</a>
            <% } %>
            <% if (navUser.hasAccess(User.FEATURE_VIEW_CUSTOMERS)) { %>
                <a href="<%= ctx %>/customers" class="btn btn-outline">Lihat &amp; Filter Nasabah</a>
            <% } %>
            <% if (navUser.hasAccess(User.FEATURE_VIEW_REPORTS)) { %>
                <a href="<%= ctx %>/reports" class="btn btn-outline">Laporan Efektivitas</a>
            <% } %>
        </div>
    </div>

    <div class="card">
        <div class="card-header">
            <div class="card-title">Kampanye Terbaru</div>
            <a href="<%= ctx %>/reports" class="btn btn-outline btn-sm">Lihat Laporan</a>
        </div>
        <% if (recentCampaigns == null || recentCampaigns.isEmpty()) { %>
            <p style="font-size:0.9rem; color:#64748b;">Belum ada kampanye pemasaran yang dibuat.</p>
        <% } else { %>
            <div class="table-wrap">
                <table class="data-table">
                    <thead>
                        <tr>
                            <th>Nama Kampanye</th>
                            <th>Status</th>
                            <th>Target</th>
                            <th>Konversi</th>
                        </tr>
                    </thead>
                    <tbody>
                        <% for (Campaign c : recentCampaigns) { %>
                        <tr>
                            <td><strong><%= esc(c.getNamaCampaign()) %></strong></td>
                            <td><span class="badge badge-primary"><%= esc(c.getStatus()) %></span></td>
                            <td><%= c.getTargetCustomers().size() %></td>
                            <td><%= String.format(Locale.US, "%.1f%%", c.getConversionRate() * 100.0) %></td>
                        </tr>
                        <% } %>
                    </tbody>
                </table>
            </div>
        <% } %>
    </div>
</div>

<div class="card" id="whatIfSimulatorWidget">
    <div class="card-header">
        <div>
            <div class="card-title">Simulasi Prediksi Nasabah Instan (What-If REST API &amp; JavaScript OOP)</div>
            <div style="font-size:0.83rem; color:#64748b; margin-top:0.15rem;">
                Uji peluang deposito satu profil nasabah secara real-time tanpa reload halaman (membandingkan Rule-Based vs Machine Learning).
            </div>
        </div>
        <span class="badge badge-primary">Live JSON API</span>
    </div>

    <form id="whatIfForm">
        <div class="grid-3">
            <div class="form-group">
                <label class="form-label">Usia Nasabah</label>
                <input type="number" name="age" class="form-control" min="17" max="120" value="34" required>
            </div>
            <div class="form-group">
                <label class="form-label">Pekerjaan</label>
                <select name="job" class="form-control">
                    <option value="management">management</option>
                    <option value="retired">retired</option>
                    <option value="student">student</option>
                    <option value="technician">technician</option>
                    <option value="admin.">admin.</option>
                    <option value="blue-collar">blue-collar</option>
                    <option value="services">services</option>
                    <option value="entrepreneur">entrepreneur</option>
                    <option value="self-employed">self-employed</option>
                    <option value="unemployed">unemployed</option>
                </select>
            </div>
            <div class="form-group">
                <label class="form-label">Saldo Rata-Rata Tahunan</label>
                <input type="number" name="balance" class="form-control" step="50" value="3500" required>
            </div>
            <div class="form-group">
                <label class="form-label">Pendidikan</label>
                <select name="education" class="form-control">
                    <option value="tertiary">tertiary</option>
                    <option value="secondary">secondary</option>
                    <option value="primary">primary</option>
                </select>
            </div>
            <div class="form-group">
                <label class="form-label">Riwayat Kampanye Sebelumnya</label>
                <select name="previousOutcome" class="form-control">
                    <option value="unknown">unknown (Belum Pernah)</option>
                    <option value="success">success (Pernah Berlangganan)</option>
                    <option value="other">other</option>
                    <option value="failure">failure</option>
                </select>
            </div>
            <div class="form-group">
                <label class="form-label">Status Pinjaman</label>
                <div style="display:flex; gap:1rem; padding-top:0.55rem; font-size:0.86rem;">
                    <label><input type="checkbox" name="hasHousingLoan" value="true"> Ada KPR</label>
                    <label><input type="checkbox" name="hasPersonalLoan" value="true"> Pinjaman Personal</label>
                </div>
            </div>
        </div>
        <button type="submit" class="btn btn-primary">Simulasikan Prediksi Sekarang</button>
    </form>

    <div id="whatIfResult" style="margin-top:1.15rem;"></div>
</div>

<%@include file="/WEB-INF/includes/footer.jsp"%>
