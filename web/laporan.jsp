<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="java.util.Locale"%>
<%@page import="model.Campaign"%>
<%@page import="model.CustomerSegment"%>
<%@page import="model.PredictionRecord"%>
<%
    request.setAttribute("activeNav", "reports");
    request.setAttribute("pageTitle", "Laporan Efektivitas Kampanye");
    request.setAttribute("pageSubtitle", "Fitur 13: Tingkat konversi kampanye dan ketepatan hasil prediksi dibandingkan realisasi aktual");
%>
<%@include file="/WEB-INF/includes/header.jsp"%>
<%
    @SuppressWarnings("unchecked")
    List<Campaign> campaigns = (List<Campaign>) request.getAttribute("campaigns");
    Campaign selectedCampaign = (Campaign) request.getAttribute("selectedCampaign");
    String reportText = (String) request.getAttribute("reportText");
    Double predAccObj = (Double) request.getAttribute("predictionAccuracy");
    double predAcc = predAccObj != null ? predAccObj : 0.0;
%>

<div class="card">
    <form action="<%= ctx %>/reports" method="get" class="form-inline">
        <div style="flex:1; min-width:250px;">
            <label class="form-label">Pilih Kampanye Pemasaran</label>
            <select name="campaignId" class="form-control">
                <% if (campaigns == null || campaigns.isEmpty()) { %>
                    <option value="">-- Belum ada kampanye --</option>
                <% } else {
                    for (Campaign c : campaigns) {
                        boolean isSelected = selectedCampaign != null
                                && c.getCampaignId().equals(selectedCampaign.getCampaignId());
                %>
                    <option value="<%= esc(c.getCampaignId()) %>" <%= isSelected ? "selected" : "" %>>
                        [<%= esc(c.getCampaignId()) %>] <%= esc(c.getNamaCampaign()) %> (<%= esc(c.getStatus()) %>)
                    </option>
                <%  }
                } %>
            </select>
        </div>
        <button type="submit" class="btn btn-primary">Tampilkan Laporan</button>
    </form>
</div>

<% if (selectedCampaign != null) {
    int recordedOutcomes = 0;
    int actualSubscribed = 0;
    for (PredictionRecord pr : selectedCampaign.getPredictions()) {
        if (pr.getActualOutcome() != null) {
            recordedOutcomes++;
            if (Boolean.TRUE.equals(pr.getActualOutcome())) {
                actualSubscribed++;
            }
        }
    }
%>
<div class="stats-grid">
    <div class="stat-card">
        <div class="stat-label">Target Nasabah</div>
        <div class="stat-value"><%= selectedCampaign.getTargetCustomers().size() %></div>
        <div class="stat-note">Total sasaran kampanye</div>
    </div>
    <div class="stat-card">
        <div class="stat-label">Sudah Dihubungi</div>
        <div class="stat-value"><%= recordedOutcomes %></div>
        <div class="stat-note">Realisasi deposito: <%= actualSubscribed %> nasabah</div>
    </div>
    <div class="stat-card">
        <div class="stat-label">Tingkat Konversi</div>
        <div class="stat-value" style="color:#059669;">
            <%= String.format(Locale.US, "%.2f%%", selectedCampaign.getConversionRate() * 100.0) %>
        </div>
        <div class="stat-note">Dari nasabah yang telah dicatat hasilnya</div>
    </div>
    <div class="stat-card">
        <div class="stat-label">Ketepatan Prediksi</div>
        <div class="stat-value" style="color:#2563eb;">
            <%= String.format(Locale.US, "%.2f%%", predAcc * 100.0) %>
        </div>
        <div class="stat-note">Kesesuaian prediksi vs hasil aktual</div>
    </div>
</div>

<div class="grid-2">
    <div class="card">
        <div class="card-header">
            <div class="card-title">Ringkasan Laporan Terstruktur</div>
        </div>
        <pre class="report-pre"><%= esc(reportText) %></pre>
    </div>

    <div class="card">
        <div class="card-header">
            <div class="card-title">Rincian Prediksi vs Hasil Aktual</div>
        </div>
        <% if (selectedCampaign.getPredictions().isEmpty()) { %>
            <p style="font-size:0.9rem; color:#64748b;">Belum ada hasil prediksi pada kampanye ini.</p>
        <% } else { %>
            <div class="table-wrap" style="max-height:360px; overflow-y:auto;">
                <table class="data-table">
                    <thead>
                        <tr>
                            <th>Nasabah</th>
                            <th>Peluang</th>
                            <th>Prediksi</th>
                            <th>Aktual</th>
                            <th>Evaluasi</th>
                        </tr>
                    </thead>
                    <tbody>
                        <% for (PredictionRecord pr : selectedCampaign.getPredictions()) { %>
                        <tr>
                            <td><code><%= esc(pr.getCustomer().getCustomerId()) %></code></td>
                            <td><%= String.format(Locale.US, "%.1f%%", pr.getProbability() * 100.0) %></td>
                            <td>
                                <span class="badge <%= pr.isPredictedSubscribe() ? "badge-primary" : "badge-neutral" %>">
                                    <%= pr.isPredictedSubscribe() ? "YA" : "TIDAK" %>
                                </span>
                            </td>
                            <td>
                                <% if (pr.getActualOutcome() == null) { %>
                                    <span class="badge badge-warning">BELUM DICATAT</span>
                                <% } else if (pr.getActualOutcome()) { %>
                                    <span class="badge badge-high">BERLANGGANAN</span>
                                <% } else { %>
                                    <span class="badge badge-neutral">TIDAK</span>
                                <% } %>
                            </td>
                            <td>
                                <% if (pr.getActualOutcome() == null) { %>
                                    -
                                <% } else if (pr.isCorrect()) { %>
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
    </div>
</div>
<% } %>

<%@include file="/WEB-INF/includes/footer.jsp"%>
