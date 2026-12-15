<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="java.util.Locale"%>
<%@page import="java.time.LocalDate"%>
<%@page import="model.Campaign"%>
<%
    request.setAttribute("activeNav", "campaigns");
    request.setAttribute("pageTitle", "Manajemen Kampanye Pemasaran");
    request.setAttribute("pageSubtitle", "Fitur 7 & 10: Buat kampanye pemasaran baru, atur model prediksi aktif, dan kelola alur kampanye");
%>
<%@include file="/WEB-INF/includes/header.jsp"%>
<%
    @SuppressWarnings("unchecked")
    List<Campaign> campaigns = (List<Campaign>) request.getAttribute("campaigns");
    String selectedModelType = (String) request.getAttribute("selectedModelType");
    String activeModelName = (String) request.getAttribute("activeModelName");
    Boolean mlTrainedObj = (Boolean) request.getAttribute("mlTrained");
    boolean mlTrained = mlTrainedObj != null && mlTrainedObj;
    String todayStr = LocalDate.now().toString();
    String nextMonthStr = LocalDate.now().plusMonths(1).toString();
%>

<div class="grid-2">
    <div class="card">
        <div class="card-header">
            <div class="card-title">Buat Kampanye Pemasaran Baru (Fitur 7)</div>
        </div>
        <form action="<%= ctx %>/campaigns" method="post">
            <input type="hidden" name="action" value="create">
            <div class="form-group">
                <label class="form-label">Nama Kampanye *</label>
                <input type="text" name="namaCampaign" class="form-control" maxlength="100" required
                       placeholder="Contoh: Promo Deposito Q4 Nasabah Prioritas">
            </div>
            <div class="grid-2" style="gap:0.8rem;">
                <div class="form-group">
                    <label class="form-label">Tanggal Mulai *</label>
                    <input type="date" name="tanggalMulai" class="form-control" value="<%= todayStr %>" required>
                </div>
                <div class="form-group">
                    <label class="form-label">Tanggal Selesai *</label>
                    <input type="date" name="tanggalSelesai" class="form-control" value="<%= nextMonthStr %>" required>
                </div>
            </div>
            <button type="submit" class="btn btn-primary btn-block">Buat Kampanye Baru</button>
        </form>
    </div>

    <div class="card">
        <div class="card-header">
            <div class="card-title">Pilih Model Prediksi Default (Fitur 10)</div>
        </div>
        <p style="font-size:0.86rem; color:#475569; margin-bottom:0.85rem;">
            Model aktif saat ini: <strong><%= esc(activeModelName) %></strong>
        </p>
        <form action="<%= ctx %>/campaigns" method="post">
            <input type="hidden" name="action" value="selectModel">
            <div class="form-group">
                <label class="form-label">Algoritma Prediksi</label>
                <select name="modelType" class="form-control">
                    <option value="RULE_BASED" <%= "RULE_BASED".equalsIgnoreCase(selectedModelType) ? "selected" : "" %>>
                        Rule-Based Baseline (Aturan Skor Karakteristik)
                    </option>
                    <option value="ML" <%= "ML".equalsIgnoreCase(selectedModelType) ? "selected" : "" %>>
                        Machine Learning - Logistic Regression <%= mlTrained ? "(Siap)" : "(Belum Dilatih Admin)" %>
                    </option>
                </select>
            </div>
            <button type="submit" class="btn btn-outline btn-block">Simpan Pilihan Model</button>
        </form>
    </div>
</div>

<div class="card">
    <div class="card-header">
        <div class="card-title">Daftar Kampanye Pemasaran (<%= campaigns != null ? campaigns.size() : 0 %>)</div>
    </div>

    <% if (campaigns == null || campaigns.isEmpty()) { %>
        <p style="font-size:0.9rem; color:#64748b;">Belum ada kampanye pemasaran. Buat kampanye pertama Anda pada form di atas.</p>
    <% } else { %>
        <div class="table-wrap">
            <table class="data-table">
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Nama Kampanye &amp; Pembuat</th>
                        <th>Periode</th>
                        <th>Status</th>
                        <th>Target</th>
                        <th>Prediksi</th>
                        <th>Konversi</th>
                        <th>Tahapan Alur Kerja</th>
                    </tr>
                </thead>
                <tbody>
                    <% for (Campaign c : campaigns) { %>
                    <tr>
                        <td><code><%= esc(c.getCampaignId()) %></code></td>
                        <td>
                            <strong><%= esc(c.getNamaCampaign()) %></strong>
                            <div style="font-size:0.76rem; color:#64748b;">
                                Oleh: <%= c.getCreatedBy() != null ? esc(c.getCreatedBy().getNamaLengkap()) : "-" %>
                            </div>
                        </td>
                        <td style="white-space:nowrap; font-size:0.82rem;">
                            <%= esc(c.getTanggalMulai()) %> s/d <%= esc(c.getTanggalSelesai()) %>
                        </td>
                        <td><span class="badge badge-primary"><%= esc(c.getStatus()) %></span></td>
                        <td><strong><%= c.getTargetCustomers().size() %></strong></td>
                        <td><%= c.getPredictions().size() %></td>
                        <td><strong><%= String.format(Locale.US, "%.1f%%", c.getConversionRate() * 100.0) %></strong></td>
                        <td>
                            <div style="display:flex; gap:0.35rem; flex-wrap:wrap;">
                                <a href="<%= ctx %>/campaigns?view=targets&campaignId=<%= esc(c.getCampaignId()) %>" class="btn btn-outline btn-sm">1. Target</a>
                                <a href="<%= ctx %>/campaigns?view=predict&campaignId=<%= esc(c.getCampaignId()) %>" class="btn btn-primary btn-sm">2. Prediksi</a>
                                <a href="<%= ctx %>/campaigns?view=segments&campaignId=<%= esc(c.getCampaignId()) %>" class="btn btn-outline btn-sm">3. Segmen</a>
                                <a href="<%= ctx %>/campaigns?view=outcomes&campaignId=<%= esc(c.getCampaignId()) %>" class="btn btn-success btn-sm">4. Hasil</a>
                            </div>
                        </td>
                    </tr>
                    <% } %>
                </tbody>
            </table>
        </div>
    <% } %>
</div>

<%@include file="/WEB-INF/includes/footer.jsp"%>
