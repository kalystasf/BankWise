<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="java.util.Locale"%>
<%@page import="model.Campaign"%>
<%@page import="model.PredictionRecord"%>
<%
    request.setAttribute("activeNav", "campaigns");
    request.setAttribute("pageTitle", "Pencatatan Hasil Aktual Kampanye");
    request.setAttribute("pageSubtitle", "Fitur 12: Mencatat apakah nasabah yang dihubungi benar-benar berlangganan deposito berjangka");
%>
<%@include file="/WEB-INF/includes/header.jsp"%>
<%
    Campaign campaign = (Campaign) request.getAttribute("campaign");
%>

<% if (campaign != null) { %>
<div class="workflow-tabs">
    <a href="<%= ctx %>/campaigns" class="btn btn-outline btn-sm">&larr; Daftar Kampanye</a>
    <a href="<%= ctx %>/campaigns?view=targets&campaignId=<%= esc(campaign.getCampaignId()) %>" class="btn btn-outline btn-sm">1. Pilih Target (<%= campaign.getTargetCustomers().size() %>)</a>
    <a href="<%= ctx %>/campaigns?view=predict&campaignId=<%= esc(campaign.getCampaignId()) %>" class="btn btn-outline btn-sm">2. Prediksi Minat (<%= campaign.getPredictions().size() %>)</a>
    <a href="<%= ctx %>/campaigns?view=segments&campaignId=<%= esc(campaign.getCampaignId()) %>" class="btn btn-outline btn-sm">3. Segmentasi</a>
    <a href="<%= ctx %>/campaigns?view=outcomes&campaignId=<%= esc(campaign.getCampaignId()) %>" class="btn btn-primary btn-sm">4. Catat Hasil</a>
    <a href="<%= ctx %>/reports?campaignId=<%= esc(campaign.getCampaignId()) %>" class="btn btn-success btn-sm">5. Buka Laporan Efektivitas &rarr;</a>
</div>

<div class="card">
    <form action="<%= ctx %>/campaigns" method="post">
        <input type="hidden" name="action" value="recordOutcome">
        <input type="hidden" name="mode" value="batch">
        <input type="hidden" name="campaignId" value="<%= esc(campaign.getCampaignId()) %>">

        <div class="card-header">
            <div>
                <div class="card-title">Realisasi Komunikasi Nasabah: <%= esc(campaign.getNamaCampaign()) %></div>
                <div style="font-size:0.84rem; color:#64748b; margin-top:0.2rem;">
                    Tingkat Konversi Saat Ini:
                    <strong><%= String.format(Locale.US, "%.2f%%", campaign.getConversionRate() * 100.0) %></strong>
                    &bull; Status: <span class="badge badge-primary"><%= esc(campaign.getStatus()) %></span>
                </div>
            </div>
            <div style="display:flex; align-items:center; gap:0.75rem; flex-wrap:wrap;">
                <label style="font-size:0.84rem; display:flex; align-items:center; gap:0.35rem; cursor:pointer;">
                    <input type="checkbox" name="markCompleted" value="COMPLETED"
                           <%= "COMPLETED".equalsIgnoreCase(campaign.getStatus()) ? "checked" : "" %>>
                    Tandai Kampanye Selesai (COMPLETED)
                </label>
                <button type="submit" class="btn btn-primary" <%= campaign.getPredictions().isEmpty() ? "disabled" : "" %>>
                    Simpan Seluruh Hasil Aktual
                </button>
            </div>
        </div>

        <% if (campaign.getPredictions().isEmpty()) { %>
            <p style="font-size:0.9rem; color:#64748b;">
                Belum ada hasil prediksi yang dapat dicatat realisasinya. Jalankan prediksi pada tab <strong>Prediksi Minat</strong> terlebih dahulu.
            </p>
        <% } else { %>
            <div class="table-wrap">
                <table class="data-table">
                    <thead>
                        <tr>
                            <th>Nasabah</th>
                            <th>Pekerjaan &amp; Usia</th>
                            <th>Peluang Prediksi</th>
                            <th>Prediksi Sistem</th>
                            <th>Hasil Aktual Setelah Dihubungi</th>
                            <th>Ketepatan</th>
                        </tr>
                    </thead>
                    <tbody>
                        <% for (PredictionRecord r : campaign.getPredictions()) {
                            Boolean actual = r.getActualOutcome();
                        %>
                        <tr>
                            <td>
                                <strong><code><%= esc(r.getCustomer().getCustomerId()) %></code></strong>
                            </td>
                            <td><%= esc(r.getCustomer().getJob()) %> (<%= r.getCustomer().getAge() %> th)</td>
                            <td><strong><%= String.format(Locale.US, "%.1f%%", r.getProbability() * 100.0) %></strong></td>
                            <td>
                                <span class="badge <%= r.isPredictedSubscribe() ? "badge-primary" : "badge-neutral" %>">
                                    <%= r.isPredictedSubscribe() ? "YA" : "TIDAK" %>
                                </span>
                            </td>
                            <td>
                                <select name="outcome_<%= esc(r.getRecordId()) %>" class="form-control" style="padding:0.4rem 0.6rem; font-size:0.84rem;">
                                    <option value="" <%= actual == null ? "selected" : "" %>>-- Belum Dihubungi --</option>
                                    <option value="true" <%= Boolean.TRUE.equals(actual) ? "selected" : "" %>>Berlangganan Deposito (YA)</option>
                                    <option value="false" <%= Boolean.FALSE.equals(actual) ? "selected" : "" %>>Menolak / Tidak Berlangganan</option>
                                </select>
                            </td>
                            <td>
                                <% if (actual == null) { %>
                                    <span class="badge badge-neutral">Menunggu</span>
                                <% } else if (r.isCorrect()) { %>
                                    <span class="badge badge-high">TEPAT</span>
                                <% } else { %>
                                    <span class="badge badge-danger">MELESET</span>
                                <% } %>
                            </td>
                        </tr>
                        <% } %>
                    </tbody>
                </table>
            </div>
        <% } %>
    </form>
</div>
<% } %>

<%@include file="/WEB-INF/includes/footer.jsp"%>
