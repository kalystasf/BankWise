<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="java.util.Locale"%>
<%@page import="java.net.URLEncoder"%>
<%@page import="model.Customer"%>
<%
    request.setAttribute("activeNav", "customers");
    request.setAttribute("pageTitle", "Data & Filter Nasabah");
    request.setAttribute("pageSubtitle", "Fitur 6: Menampilkan, mencari, memfilter (method overloading), dan memperbarui data nasabah");
%>
<%@include file="/WEB-INF/includes/header.jsp"%>
<%
    @SuppressWarnings("unchecked")
    List<Customer> customers = (List<Customer>) request.getAttribute("customers");
    @SuppressWarnings("unchecked")
    List<String> availableJobs = (List<String>) request.getAttribute("availableJobs");
    Customer editCustomer = (Customer) request.getAttribute("editCustomer");
    String activeFilterType = (String) request.getAttribute("activeFilterType");
    String selectedJob = (String) request.getAttribute("selectedJob");
    String searchedCustomerId = (String) request.getAttribute("searchedCustomerId");
    String minAge = (String) request.getAttribute("minAge");
    String maxAge = (String) request.getAttribute("maxAge");
    Integer totalFilteredObj = (Integer) request.getAttribute("totalFilteredCustomers");
    int totalFiltered = totalFilteredObj != null ? totalFilteredObj : 0;
    Integer currPageObj = (Integer) request.getAttribute("currentPage");
    int currentPage = currPageObj != null ? currPageObj : 1;
    Integer totPagesObj = (Integer) request.getAttribute("totalPages");
    int totalPages = totPagesObj != null ? totPagesObj : 1;

    StringBuilder queryBase = new StringBuilder();
    if ("job".equals(activeFilterType) && selectedJob != null) {
        queryBase.append("filterType=job&job=").append(URLEncoder.encode(selectedJob, "UTF-8")).append("&");
    } else if ("age".equals(activeFilterType) && minAge != null && maxAge != null) {
        queryBase.append("filterType=age&minAge=").append(URLEncoder.encode(minAge, "UTF-8"))
                 .append("&maxAge=").append(URLEncoder.encode(maxAge, "UTF-8")).append("&");
    } else if ("id".equals(activeFilterType) && searchedCustomerId != null) {
        queryBase.append("filterType=id&customerId=").append(URLEncoder.encode(searchedCustomerId, "UTF-8")).append("&");
    }
%>

<% if (editCustomer != null) { %>
<div class="card" style="border:2px solid #2563eb; background:#f8fafc;">
    <div class="card-header">
        <div class="card-title">Perbarui Data Nasabah: <code><%= esc(editCustomer.getCustomerId()) %></code></div>
        <a href="<%= ctx %>/customers" class="btn btn-outline btn-sm">Batal</a>
    </div>
    <form action="<%= ctx %>/customers" method="post">
        <input type="hidden" name="action" value="update">
        <input type="hidden" name="customerId" value="<%= esc(editCustomer.getCustomerId()) %>">
        <div class="grid-3">
            <div class="form-group">
                <label class="form-label">Usia (17-120) *</label>
                <input type="number" name="age" class="form-control" min="17" max="120" value="<%= editCustomer.getAge() %>" required>
            </div>
            <div class="form-group">
                <label class="form-label">Pekerjaan *</label>
                <input type="text" name="job" class="form-control" value="<%= esc(editCustomer.getJob()) %>" required>
            </div>
            <div class="form-group">
                <label class="form-label">Saldo Tahunan *</label>
                <input type="number" step="0.01" name="balance" class="form-control" value="<%= editCustomer.getBalance() %>" required>
            </div>
            <div class="form-group">
                <label class="form-label">Status Pernikahan *</label>
                <select name="marital" class="form-control">
                    <option value="married" <%= "married".equalsIgnoreCase(editCustomer.getMarital()) ? "selected" : "" %>>married</option>
                    <option value="single" <%= "single".equalsIgnoreCase(editCustomer.getMarital()) ? "selected" : "" %>>single</option>
                    <option value="divorced" <%= "divorced".equalsIgnoreCase(editCustomer.getMarital()) ? "selected" : "" %>>divorced</option>
                </select>
            </div>
            <div class="form-group">
                <label class="form-label">Pendidikan *</label>
                <select name="education" class="form-control">
                    <option value="primary" <%= "primary".equalsIgnoreCase(editCustomer.getEducation()) ? "selected" : "" %>>primary</option>
                    <option value="secondary" <%= "secondary".equalsIgnoreCase(editCustomer.getEducation()) ? "selected" : "" %>>secondary</option>
                    <option value="tertiary" <%= "tertiary".equalsIgnoreCase(editCustomer.getEducation()) ? "selected" : "" %>>tertiary</option>
                    <option value="unknown" <%= "unknown".equalsIgnoreCase(editCustomer.getEducation()) ? "selected" : "" %>>unknown</option>
                </select>
            </div>
            <div class="form-group">
                <label class="form-label">Saluran Kontak *</label>
                <select name="contactType" class="form-control">
                    <option value="cellular" <%= "cellular".equalsIgnoreCase(editCustomer.getContactType()) ? "selected" : "" %>>cellular</option>
                    <option value="telephone" <%= "telephone".equalsIgnoreCase(editCustomer.getContactType()) ? "selected" : "" %>>telephone</option>
                    <option value="unknown" <%= "unknown".equalsIgnoreCase(editCustomer.getContactType()) ? "selected" : "" %>>unknown</option>
                </select>
            </div>
            <div class="form-group">
                <label class="form-label">Pinjaman Perumahan (KPR)</label>
                <select name="hasHousingLoan" class="form-control">
                    <option value="true" <%= editCustomer.isHasHousingLoan() ? "selected" : "" %>>Ya</option>
                    <option value="false" <%= !editCustomer.isHasHousingLoan() ? "selected" : "" %>>Tidak</option>
                </select>
            </div>
            <div class="form-group">
                <label class="form-label">Pinjaman Personal</label>
                <select name="hasPersonalLoan" class="form-control">
                    <option value="true" <%= editCustomer.isHasPersonalLoan() ? "selected" : "" %>>Ya</option>
                    <option value="false" <%= !editCustomer.isHasPersonalLoan() ? "selected" : "" %>>Tidak</option>
                </select>
            </div>
            <div class="form-group" style="display:flex; align-items:flex-end;">
                <button type="submit" class="btn btn-success btn-block">Simpan Perubahan Data</button>
            </div>
        </div>
    </form>
</div>
<% } %>

<div class="grid-3">
    <div class="card">
        <div class="card-header">
            <div class="card-title">Filter Pekerjaan (Overloading #1)</div>
        </div>
        <form action="<%= ctx %>/customers" method="get" class="form-inline">
            <input type="hidden" name="filterType" value="job">
            <div style="flex:1; min-width:150px;">
                <label class="form-label">Jenis Pekerjaan</label>
                <select name="job" class="form-control">
                    <option value="ALL">-- Semua Pekerjaan --</option>
                    <% if (availableJobs != null) {
                        for (String j : availableJobs) { %>
                    <option value="<%= esc(j) %>" <%= j.equalsIgnoreCase(selectedJob) ? "selected" : "" %>>
                        <%= esc(j) %>
                    </option>
                    <%  }
                    } %>
                </select>
            </div>
            <button type="submit" class="btn btn-primary">Filter</button>
            <a href="<%= ctx %>/customers" class="btn btn-outline">Reset</a>
        </form>
    </div>

    <div class="card">
        <div class="card-header">
            <div class="card-title">Filter Rentang Usia (Overloading #2)</div>
        </div>
        <form action="<%= ctx %>/customers" method="get" class="form-inline">
            <input type="hidden" name="filterType" value="age">
            <div style="flex:1; min-width:80px;">
                <label class="form-label">Min</label>
                <input type="number" name="minAge" class="form-control" min="17" max="120"
                       value="<%= minAge != null ? esc(minAge) : "25" %>" required>
            </div>
            <div style="flex:1; min-width:80px;">
                <label class="form-label">Maks</label>
                <input type="number" name="maxAge" class="form-control" min="17" max="120"
                       value="<%= maxAge != null ? esc(maxAge) : "55" %>" required>
            </div>
            <button type="submit" class="btn btn-primary">Filter</button>
        </form>
    </div>

    <div class="card">
        <div class="card-header">
            <div class="card-title">Cari ID Nasabah (findById)</div>
        </div>
        <form action="<%= ctx %>/customers" method="get" class="form-inline">
            <input type="hidden" name="filterType" value="id">
            <div style="flex:1; min-width:140px;">
                <label class="form-label">Customer ID</label>
                <input type="text" name="customerId" class="form-control"
                       value="<%= searchedCustomerId != null ? esc(searchedCustomerId) : "" %>"
                       placeholder="CUST-00001" required>
            </div>
            <button type="submit" class="btn btn-primary">Cari</button>
        </form>
    </div>
</div>

<div class="card">
    <div class="card-header">
        <div class="card-title">Daftar Nasabah Ditemukan: <%= totalFiltered %> Nasabah</div>
        <span class="badge badge-neutral">Halaman <%= currentPage %> dari <%= totalPages %></span>
    </div>

    <% if (customers == null || customers.isEmpty()) { %>
        <p style="font-size:0.9rem; color:#64748b;">Tidak ada data nasabah yang sesuai kriteria filter.</p>
    <% } else { %>
        <div class="table-wrap">
            <table class="data-table">
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Usia &amp; Kelompok</th>
                        <th>Pekerjaan</th>
                        <th>Pernikahan</th>
                        <th>Pendidikan</th>
                        <th>Saldo</th>
                        <th>KPR / Pinjaman</th>
                        <th>Kontak</th>
                        <th>Riwayat Lalu</th>
                        <th>Deposito</th>
                        <th>Aksi</th>
                    </tr>
                </thead>
                <tbody>
                    <% for (Customer c : customers) { %>
                    <tr>
                        <td><code><%= esc(c.getCustomerId()) %></code></td>
                        <td>
                            <strong><%= c.getAge() %> th</strong>
                            <div style="font-size:0.75rem; color:#64748b;"><%= esc(c.getAgeGroup()) %></div>
                        </td>
                        <td><%= esc(c.getJob()) %></td>
                        <td><%= esc(c.getMarital()) %></td>
                        <td><%= esc(c.getEducation()) %></td>
                        <td><%= String.format(Locale.US, "%,.0f", c.getBalance()) %></td>
                        <td>
                            KPR: <%= c.isHasHousingLoan() ? "Ya" : "Tidak" %> |
                            Personal: <%= c.isHasPersonalLoan() ? "Ya" : "Tidak" %>
                        </td>
                        <td><%= esc(c.getContactType()) %> (<%= c.getCampaignContacts() %>x)</td>
                        <td><%= esc(c.getPreviousOutcome()) %></td>
                        <td>
                            <span class="badge <%= c.isSubscribed() ? "badge-high" : "badge-neutral" %>">
                                <%= c.isSubscribed() ? "YA" : "TIDAK" %>
                            </span>
                        </td>
                        <td>
                            <a href="<%= ctx %>/customers?editId=<%= esc(c.getCustomerId()) %>&page=<%= currentPage %>"
                               class="btn btn-outline btn-sm">Edit</a>
                        </td>
                    </tr>
                    <% } %>
                </tbody>
            </table>
        </div>

        <div class="pagination">
            <div style="font-size:0.84rem; color:#64748b;">
                Menampilkan <%= customers.size() %> baris pada halaman ini.
            </div>
            <div style="display:flex; gap:0.45rem;">
                <% if (currentPage > 1) { %>
                    <a class="btn btn-outline btn-sm" href="<%= ctx %>/customers?<%= queryBase %>page=<%= currentPage - 1 %>">&laquo; Sebelumnya</a>
                <% } %>
                <% if (currentPage < totalPages) { %>
                    <a class="btn btn-outline btn-sm" href="<%= ctx %>/customers?<%= queryBase %>page=<%= currentPage + 1 %>">Berikutnya &raquo;</a>
                <% } %>
            </div>
        </div>
    <% } %>
</div>

<%@include file="/WEB-INF/includes/footer.jsp"%>
