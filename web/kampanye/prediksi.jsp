<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="java.util.Locale"%>
<%@page import="model.Campaign"%>
<%@page import="model.PredictionRecord"%>
<%
    request.setAttribute("activeNav", "campaigns");
    request.setAttribute("pageTitle", "Prediksi Minat Deposito Nasabah");
    request.setAttribute("pageSubtitle", "Fitur 9 & 10: Memilih model prediksi dan menghitung peluang berlangganan setiap nasabah target");
%>
<%@include file="/WEB-INF/includes/header.jsp"%>
<%
    Campaign campaign = (Campaign) request.getAttribute("campaign");
    String selectedModelType = (String) request.getAttribute("selectedModelType");
    Boolean mlTrainedObj = (Boolean) request.getAttribute("mlTrained");
    boolean mlTrained = mlTrainedObj != null && mlTrainedObj;
%>

<% if (campaign != null) { %>
<div class="workflow-tabs">
    <a href="<%= ctx %>/campaigns" class="btn btn-outline btn-sm">&larr; Daftar Kampanye</a>
    <a href="<%= ctx %>/campaigns?view=targets&campaignId=<%= esc(campaign.getCampaignId()) %>" class="btn btn-outline btn-sm">1. Pilih Target (<%= campaign.getTargetCustomers().size() %>)</a>
    <a href="<%= ctx %>/campaigns?view=predict&campaignId=<%= esc(campaign.getCampaignId()) %>" class="btn btn-primary btn-sm">2. Prediksi Minat (<%= campaign.getPredictions().size() %>)</a>
    <a href="<%= ctx %>/campaigns?view=segments&campaignId=<%= esc(campaign.getCampaignId()) %>" class="btn btn-outline btn-sm">3. Segmentasi</a>
    <a href="<%= ctx %>/campaigns?view=outcomes&campaignId=<%= esc(campaign.getCampaignId()) %>" class="btn btn-outline btn-sm">4. Catat Hasil</a>
</div>

<div class="card">
    <div class="card-header">
        <div>
            <div class="card-title">Eksekusi Prediksi untuk Kampanye: <%= esc(campaign.getNamaCampaign()) %></div>
            <div style="font-size:0.84rem; color:#64748b; margin-top:0.2rem;">
                Target terdaftar: <strong><%= campaign.getTargetCustomers().size() %></strong> nasabah.
            </div>
        </div>
    </div>

    <form action="<%= ctx %>/campaigns" method="post" class="form-inline">
        <input type="hidden" name="action" value="runPrediction">
        <input type="hidden" name="campaignId" value="<%= esc(campaign.getCampaignId()) %>">
        <div style="flex:1; min-width:260px;">
            <label class="form-label">Pilih Model Prediksi (Polimorfisme PredictionService)</label>
            <select name="modelType" class="form-control">
                <option value="RULE_BASED" <%= "RULE_BASED".equalsIgnoreCase(selectedModelType) ? "selected" : "" %>>
                    Rule-Based Baseline (Skor Aturan Saldo, Pinjaman &amp; Riwayat)
                </option>
                <option value="ML" <%= "ML".equalsIgnoreCase(selectedModelType) ? "selected" : "" %>>
                    Machine Learning - Logistic Regression <%= mlTrained ? "(Terlatih)" : "(Belum Dilatih)" %>
                </option>
            </select>
        </div>
        <button type="submit" class="btn btn-primary" <%= campaign.getTargetCustomers().isEmpty() ? "disabled" : "" %>>
            Jalankan Prediksi Sekarang
        </button>
        <% if (!campaign.getPredictions().isEmpty()) { %>
            <a href="<%= ctx %>/campaigns?view=segments&campaignId=<%= esc(campaign.getCampaignId()) %>" class="btn btn-success">
                Lihat Segmentasi Potensi &rarr;
            </a>
        <% } %>
    </form>
</div>

<div class="card">
    <div class="card-header">
        <div class="card-title">Hasil Prediksi Nasabah Target (<%= campaign.getPredictions().size() %> Record)</div>
    </div>

    <% if (campaign.getPredictions().isEmpty()) { %>
        <p style="font-size:0.9rem; color:#64748b;">
            Belum ada hasil prediksi. Pastikan nasabah target sudah dipilih, lalu klik <strong>Jalankan Prediksi Sekarang</strong>.
        </p>
    <% } else { %>
        <div class="table-wrap">
            <table class="data-table">
                <thead>
                    <tr>
                        <th>ID Record</th>
                        <th>Nasabah</th>
                        <th>Usia / Pekerjaan</th>
                        <th>Saldo</th>
                        <th>Probabilitas Minat</th>
                        <th>Label Prediksi</th>
                        <th>Potensi</th>
                        <th>Model</th>
                    </tr>
                </thead>
                <tbody>
                    <% for (PredictionRecord r : campaign.getPredictions()) {
                        String pot = r.getPotentialLevel();
                        String potClass = "TINGGI".equals(pot) ? "badge-high"
                                : ("SEDANG".equals(pot) ? "badge-medium" : "badge-low");
                    %>
                    <tr>
                        <td><code><%= esc(r.getRecordId()) %></code></td>
                        <td><strong><%= esc(r.getCustomer().getCustomerId()) %></strong></td>
                        <td><%= r.getCustomer().getAge() %> th &bull; <%= esc(r.getCustomer().getJob()) %></td>
                        <td><%= String.format(Locale.US, "%,.0f", r.getCustomer().getBalance()) %></td>
                        <td>
                            <div class="prob-bar-track">
                                <div class="prob-bar-fill" style="width:<%= Math.round(r.getProbability() * 100) %>%;"></div>
                            </div>
                            <strong><%= String.format(Locale.US, "%.1f%%", r.getProbability() * 100.0) %></strong>
                        </td>
                        <td>
                            <span class="badge <%= r.isPredictedSubscribe() ? "badge-primary" : "badge-neutral" %>">
                                <%= r.isPredictedSubscribe() ? "TERTARIK (YA)" : "TIDAK" %>
                            </span>
                        </td>
                        <td><span class="badge <%= potClass %>"><%= esc(pot) %></span></td>
                        <td style="font-size:0.8rem; color:#64748b;"><%= esc(r.getModelName()) %></td>
                    </tr>
                    <% } %>
                </tbody>
            </table>
        </div>
    <% } %>
</div>
<% } %>

<%@include file="/WEB-INF/includes/footer.jsp"%>
