<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="java.util.Locale"%>
<%@page import="model.Customer"%>
<%
    request.setAttribute("activeNav", "dataset");
    request.setAttribute("pageTitle", "Import & Pembersihan Dataset");
    request.setAttribute("pageSubtitle", "Fitur 3: Unggah file CSV Bank Marketing, bersihkan data, dan simpan ke database MySQL");
%>
<%@include file="/WEB-INF/includes/header.jsp"%>
<%
    Integer totalInDbObj = (Integer) request.getAttribute("totalCustomersInDb");
    int totalInDb = totalInDbObj != null ? totalInDbObj : 0;
    @SuppressWarnings("unchecked")
    List<Customer> previewCustomers = (List<Customer>) request.getAttribute("previewCustomers");
%>

<div class="grid-2">
    <div class="card">
        <div class="card-header">
            <div class="card-title">Unggah File CSV dari Komputer</div>
        </div>
        <form action="<%= ctx %>/dataset" method="post" enctype="multipart/form-data">
            <input type="hidden" name="sourceMode" value="upload">
            <div class="form-group">
                <label class="form-label">Pilih File CSV Dataset (pemisah <code>;</code> atau <code>,</code>)</label>
                <input type="file" name="csvFile" accept=".csv,text/csv" class="form-control" required>
            </div>
            <p style="font-size:0.82rem; color:#64748b; margin-bottom:1rem;">
                Sistem otomatis mendeteksi delimiter CSV, menormalisasi nilai kategorikal kosong menjadi
                <code>unknown</code>, memvalidasi rentang usia &amp; saldo, lalu menyimpan secara batch.
            </p>
            <button type="submit" class="btn btn-primary btn-block">Unggah, Bersihkan &amp; Simpan ke Database</button>
        </form>
    </div>

    <div class="card">
        <div class="card-header">
            <div class="card-title">Import Cepat dari Path Server Lokal</div>
        </div>
        <form action="<%= ctx %>/dataset" method="post">
            <input type="hidden" name="sourceMode" value="localPath">
            <div class="form-group">
                <label class="form-label">Lokasi File CSV di Server</label>
                <input type="text" name="filePath" class="form-control" value="D:\BANKWISE\bank.csv" required>
            </div>
            <p style="font-size:0.82rem; color:#64748b; margin-bottom:1rem;">
                Data nasabah saat ini di database <code>bankwise_db</code>:
                <strong><%= totalInDb %> baris</strong>.
            </p>
            <button type="submit" class="btn btn-success btn-block">Muat Langsung File CSV Lokal</button>
        </form>
    </div>
</div>

<div class="card">
    <div class="card-header">
        <div class="card-title">Pratinjau Data Nasabah Tersimpan (15 Baris Pertama dari Total <%= totalInDb %>)</div>
        <% if (totalInDb > 0) { %>
            <a href="<%= ctx %>/models?page=latih" class="btn btn-primary btn-sm">Lanjut ke Pelatihan Model &rarr;</a>
        <% } %>
    </div>

    <% if (previewCustomers == null || previewCustomers.isEmpty()) { %>
        <p style="font-size:0.9rem; color:#64748b;">Belum ada data nasabah di database. Silakan import file CSV di atas.</p>
    <% } else { %>
        <div class="table-wrap">
            <table class="data-table">
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Usia</th>
                        <th>Pekerjaan</th>
                        <th>Status</th>
                        <th>Pendidikan</th>
                        <th>Saldo</th>
                        <th>KPR</th>
                        <th>Pinjaman</th>
                        <th>Kontak</th>
                        <th>Riwayat</th>
                        <th>Deposito</th>
                    </tr>
                </thead>
                <tbody>
                    <% for (Customer c : previewCustomers) { %>
                    <tr>
                        <td><code><%= esc(c.getCustomerId()) %></code></td>
                        <td><%= c.getAge() %></td>
                        <td><%= esc(c.getJob()) %></td>
                        <td><%= esc(c.getMarital()) %></td>
                        <td><%= esc(c.getEducation()) %></td>
                        <td><%= String.format(Locale.US, "%,.0f", c.getBalance()) %></td>
                        <td><%= c.isHasHousingLoan() ? "Ya" : "Tidak" %></td>
                        <td><%= c.isHasPersonalLoan() ? "Ya" : "Tidak" %></td>
                        <td><%= esc(c.getContactType()) %></td>
                        <td><%= esc(c.getPreviousOutcome()) %></td>
                        <td>
                            <span class="badge <%= c.isSubscribed() ? "badge-high" : "badge-neutral" %>">
                                <%= c.isSubscribed() ? "YA" : "TIDAK" %>
                            </span>
                        </td>
                    </tr>
                    <% } %>
                </tbody>
            </table>
        </div>
    <% } %>
</div>

<%@include file="/WEB-INF/includes/footer.jsp"%>
