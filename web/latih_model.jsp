<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.Locale"%>
<%
    request.setAttribute("activeNav", "train");
    request.setAttribute("pageTitle", "Pelatihan Model Machine Learning");
    request.setAttribute("pageSubtitle", "Fitur 4: Membagi dataset latih & uji, lalu melatih model Logistic Regression");
%>
<%@include file="/WEB-INF/includes/header.jsp"%>
<%
    Boolean mlTrainedObj = (Boolean) request.getAttribute("mlTrained");
    boolean mlTrained = mlTrainedObj != null && mlTrainedObj;
    Double mlThresholdObj = (Double) request.getAttribute("mlThreshold");
    double mlThreshold = mlThresholdObj != null ? mlThresholdObj : 0.50;
    Integer datasetSizeObj = (Integer) request.getAttribute("datasetSize");
    int datasetSize = datasetSizeObj != null ? datasetSizeObj : 0;
    Integer selectedRatioObj = (Integer) request.getAttribute("selectedTrainRatio");
    int selectedRatio = selectedRatioObj != null ? selectedRatioObj : 80;

    Integer lastTrainCount = (Integer) application.getAttribute("lastTrainCount");
    Integer lastTestCount = (Integer) application.getAttribute("lastTestCount");
    Long lastTrainDuration = (Long) application.getAttribute("lastTrainDurationMs");
%>

<div class="grid-2">
    <div class="card">
        <div class="card-header">
            <div class="card-title">Konfigurasi Pembagian Data &amp; Pelatihan</div>
        </div>
        <form action="<%= ctx %>/models" method="post">
            <input type="hidden" name="action" value="train">
            <div class="form-group">
                <label class="form-label">Total Dataset Tersedia di Database</label>
                <input type="text" class="form-control" value="<%= datasetSize %> nasabah" readonly style="background:#f8fafc;">
            </div>
            <div class="form-group">
                <label class="form-label">Rasio Pembagian Data Latih (Training) vs Data Uji (Testing)</label>
                <select name="trainRatio" class="form-control">
                    <option value="80" <%= selectedRatio == 80 ? "selected" : "" %>>80% Data Latih / 20% Data Uji (Rekomendasi)</option>
                    <option value="70" <%= selectedRatio == 70 ? "selected" : "" %>>70% Data Latih / 30% Data Uji</option>
                    <option value="75" <%= selectedRatio == 75 ? "selected" : "" %>>75% Data Latih / 25% Data Uji</option>
                    <option value="85" <%= selectedRatio == 85 ? "selected" : "" %>>85% Data Latih / 15% Data Uji</option>
                </select>
            </div>
            <p style="font-size:0.83rem; color:#64748b; margin-bottom:1.1rem;">
                Algoritma menggunakan <strong>Class-Weighted Logistic Regression</strong> dengan
                standardisasi Z-Score pada atribut numerik, One-Hot Encoding pada atribut kategorikal,
                dan kalibrasi threshold otomatis untuk mengatasi ketidakseimbangan kelas deposito.
            </p>
            <button type="submit" class="btn btn-primary btn-block" <%= datasetSize < 10 ? "disabled" : "" %>>
                Latih Model Machine Learning Sekarang
            </button>
        </form>
    </div>

    <div class="card">
        <div class="card-header">
            <div class="card-title">Status Model Saat Ini</div>
        </div>
        <div style="margin-bottom:1rem;">
            <div style="font-size:0.85rem; color:#64748b;">Nama Algoritma</div>
            <div style="font-weight:700; font-size:1.05rem;"><%= esc(request.getAttribute("mlModelName")) %></div>
        </div>
        <div style="margin-bottom:1rem;">
            <div style="font-size:0.85rem; color:#64748b;">Status Pelatihan</div>
            <div style="margin-top:0.25rem;">
                <% if (mlTrained) { %>
                    <span class="badge badge-high">SUDAH DILATIH &amp; SIAP PREDIKSI</span>
                <% } else { %>
                    <span class="badge badge-warning">BELUM DILATIH</span>
                <% } %>
            </div>
        </div>
        <div style="margin-bottom:1rem;">
            <div style="font-size:0.85rem; color:#64748b;">Ambang Keputusan (Decision Threshold)</div>
            <div style="font-weight:700;"><%= String.format(Locale.US, "%.2f", mlThreshold) %></div>
        </div>

        <% if (lastTrainCount != null && lastTestCount != null) { %>
        <div class="alert alert-info" style="margin-bottom:1rem;">
            <div>
                Pelatihan terakhir: <strong><%= lastTrainCount %></strong> data latih,
                <strong><%= lastTestCount %></strong> data uji
                (<%= lastTrainDuration != null ? lastTrainDuration : 0 %> ms).
            </div>
        </div>
        <% } %>

        <a href="<%= ctx %>/models?page=evaluasi" class="btn btn-success btn-block">
            Buka Evaluasi &amp; Perbandingan Model &rarr;
        </a>
    </div>
</div>

<%@include file="/WEB-INF/includes/footer.jsp"%>
