<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="java.util.Locale"%>
<%@page import="service.EvaluationResult"%>
<%
    request.setAttribute("activeNav", "evaluasi");
    request.setAttribute("pageTitle", "Evaluasi & Perbandingan Model");
    request.setAttribute("pageSubtitle", "Fitur 5: Membandingkan performa Machine Learning dengan Rule-Based menggunakan Accuracy, Precision, Recall, dan F1-Score");
%>
<%@include file="/WEB-INF/includes/header.jsp"%>
<%
    Boolean mlTrainedObj = (Boolean) request.getAttribute("mlTrained");
    boolean mlTrained = mlTrainedObj != null && mlTrainedObj;
    @SuppressWarnings("unchecked")
    List<EvaluationResult> evalResults = (List<EvaluationResult>) request.getAttribute("evaluationResults");
    Integer testSampleCountObj = (Integer) request.getAttribute("testSampleCount");
    int testSampleCount = testSampleCountObj != null ? testSampleCountObj : 0;
%>

<div class="card">
    <div class="card-header">
        <div>
            <div class="card-title">Komparasi Metrik Evaluasi pada Data Uji</div>
            <% if (testSampleCount > 0) { %>
                <div style="font-size:0.83rem; color:#64748b; margin-top:0.2rem;">
                    Dievaluasi terhadap <strong><%= testSampleCount %></strong> data nasabah uji yang tidak dipakai saat pelatihan.
                </div>
            <% } %>
        </div>
        <div style="display:flex; gap:0.5rem;">
            <form action="<%= ctx %>/models" method="post" style="display:inline;">
                <input type="hidden" name="action" value="compare">
                <button type="submit" class="btn btn-primary btn-sm">Jalankan Evaluasi Ulang</button>
            </form>
            <a href="<%= ctx %>/models?page=latih" class="btn btn-outline btn-sm">Ke Halaman Latih Model</a>
        </div>
    </div>

    <% if (!mlTrained && (evalResults == null || evalResults.isEmpty())) { %>
        <div class="alert alert-info">
            <div>
                Model Machine Learning belum dilatih. Silakan buka menu
                <a href="<%= ctx %>/models?page=latih"><strong>Pelatihan Model ML</strong></a>
                terlebih dahulu, atau klik <em>Jalankan Evaluasi Ulang</em> untuk menguji penanganan
                <code>ModelNotTrainedException</code>.
            </div>
        </div>
    <% } %>

    <% if (evalResults != null && !evalResults.isEmpty()) { %>
        <div class="table-wrap" style="margin-bottom:1.4rem;">
            <table class="data-table">
                <thead>
                    <tr>
                        <th>Nama Model Prediksi</th>
                        <th>Accuracy</th>
                        <th>Precision</th>
                        <th>Recall</th>
                        <th>F1-Score</th>
                        <th>Specificity</th>
                        <th>Balanced Acc.</th>
                        <th>TP</th>
                        <th>FP</th>
                        <th>TN</th>
                        <th>FN</th>
                    </tr>
                </thead>
                <tbody>
                    <% for (EvaluationResult r : evalResults) { %>
                    <tr>
                        <td><strong><%= esc(r.getModelName()) %></strong></td>
                        <td>
                            <div class="prob-bar-track"><div class="prob-bar-fill" style="width:<%= Math.round(r.getAccuracy() * 100) %>%;"></div></div>
                            <strong><%= String.format(Locale.US, "%.2f%%", r.getAccuracy() * 100.0) %></strong>
                        </td>
                        <td><%= String.format(Locale.US, "%.2f%%", r.getPrecision() * 100.0) %></td>
                        <td><%= String.format(Locale.US, "%.2f%%", r.getRecall() * 100.0) %></td>
                        <td>
                            <span class="badge badge-primary">
                                <%= String.format(Locale.US, "%.2f%%", r.getF1Score() * 100.0) %>
                            </span>
                        </td>
                        <td><%= String.format(Locale.US, "%.2f%%", r.getSpecificity() * 100.0) %></td>
                        <td><%= String.format(Locale.US, "%.2f%%", r.getBalancedAccuracy() * 100.0) %></td>
                        <td><%= r.getTruePositive() %></td>
                        <td><%= r.getFalsePositive() %></td>
                        <td><%= r.getTrueNegative() %></td>
                        <td><%= r.getFalseNegative() %></td>
                    </tr>
                    <% } %>
                </tbody>
            </table>
        </div>

        <div style="margin-bottom:1.4rem;">
            <div style="font-weight:700; font-size:0.95rem; margin-bottom:0.65rem; color:#0f172a;">
                Visualisasi Grafik Perbandingan Metrik (via Backend JSON API &amp; JS OOP)
            </div>
            <div id="apiEvalChartWidget"></div>
        </div>

        <div class="grid-2">
            <% for (EvaluationResult r : evalResults) { %>
            <div class="card" style="margin-bottom:0; background:#f8fafc;">
                <div class="card-title" style="margin-bottom:0.75rem;">Confusion Matrix: <%= esc(r.getModelName()) %></div>
                <table class="data-table" style="background:#fff;">
                    <thead>
                        <tr>
                            <th></th>
                            <th>Prediksi: YA</th>
                            <th>Prediksi: TIDAK</th>
                        </tr>
                    </thead>
                    <tbody>
                        <tr>
                            <th>Aktual: YA</th>
                            <td><span class="badge badge-high">TP = <%= r.getTruePositive() %></span></td>
                            <td><span class="badge badge-danger">FN = <%= r.getFalseNegative() %></span></td>
                        </tr>
                        <tr>
                            <th>Aktual: TIDAK</th>
                            <td><span class="badge badge-warning">FP = <%= r.getFalsePositive() %></span></td>
                            <td><span class="badge badge-neutral">TN = <%= r.getTrueNegative() %></span></td>
                        </tr>
                    </tbody>
                </table>
            </div>
            <% } %>
        </div>
    <% } %>
</div>

<%@include file="/WEB-INF/includes/footer.jsp"%>
