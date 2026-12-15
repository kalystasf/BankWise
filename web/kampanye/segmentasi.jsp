<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="java.util.Locale"%>
<%@page import="model.Campaign"%>
<%@page import="model.Customer"%>
<%@page import="model.CustomerSegment"%>
<%
    request.setAttribute("activeNav", "campaigns");
    request.setAttribute("pageTitle", "Segmentasi Potensi Nasabah");
    request.setAttribute("pageSubtitle", "Fitur 11: Mengelompokkan nasabah target ke segmen potensi Tinggi, Sedang, dan Rendah");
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
    <a href="<%= ctx %>/campaigns?view=segments&campaignId=<%= esc(campaign.getCampaignId()) %>" class="btn btn-primary btn-sm">3. Segmentasi</a>
    <a href="<%= ctx %>/campaigns?view=outcomes&campaignId=<%= esc(campaign.getCampaignId()) %>" class="btn btn-outline btn-sm">4. Catat Hasil</a>
</div>

<div class="card">
    <div class="card-header">
        <div>
            <div class="card-title">Ringkasan Segmen Kampanye: <%= esc(campaign.getNamaCampaign()) %></div>
        </div>
        <div style="display:flex; gap:0.5rem;">
            <form action="<%= ctx %>/campaigns" method="post" style="display:inline;">
                <input type="hidden" name="action" value="showSegments">
                <input type="hidden" name="campaignId" value="<%= esc(campaign.getCampaignId()) %>">
                <button type="submit" class="btn btn-outline btn-sm">Perbarui Segmentasi</button>
            </form>
            <a href="<%= ctx %>/campaigns?view=outcomes&campaignId=<%= esc(campaign.getCampaignId()) %>" class="btn btn-success btn-sm">
                Lanjut Catat Hasil Kampanye &rarr;
            </a>
        </div>
    </div>

    <% if (campaign.getSegments().isEmpty()) { %>
        <p style="font-size:0.9rem; color:#64748b;">
            Segmentasi belum tersedia. Silakan jalankan prediksi terlebih dahulu pada tab <strong>Prediksi Minat</strong>.
        </p>
    <% } else { %>
        <div class="grid-3" style="margin-bottom:1.2rem;">
            <% for (CustomerSegment seg : campaign.getSegments()) {
                String badgeStyle = seg.getSegmentName().toLowerCase().contains("tinggi") ? "badge-high"
                        : (seg.getSegmentName().toLowerCase().contains("sedang") ? "badge-medium" : "badge-low");
            %>
            <div class="stat-card" style="background:#f8fafc;">
                <span class="badge <%= badgeStyle %>"><%= esc(seg.getSegmentName()) %></span>
                <div class="stat-value"><%= seg.getSize() %> <span style="font-size:0.95rem; font-weight:500;">nasabah</span></div>
                <div class="stat-note">
                    Rentang Probabilitas:
                    <%= String.format(Locale.US, "%.0f%% - %.0f%%", seg.getMinProbability() * 100, seg.getMaxProbability() * 100) %>
                </div>
            </div>
            <% } %>
        </div>

        <% for (CustomerSegment seg : campaign.getSegments()) { %>
        <div style="margin-top:1.25rem;">
            <h3 style="font-size:0.98rem; margin-bottom:0.6rem; color:#1e293b;">
                <%= esc(seg.getSegmentName()) %> (<%= seg.getSize() %> anggota)
            </h3>
            <% if (seg.getMembers().isEmpty()) { %>
                <p style="font-size:0.84rem; color:#64748b;">Tidak ada nasabah pada rentang segmen ini.</p>
            <% } else { %>
                <div class="table-wrap" style="max-height:240px; overflow-y:auto;">
                    <table class="data-table">
                        <thead>
                            <tr>
                                <th>Customer ID</th>
                                <th>Usia &amp; Kelompok</th>
                                <th>Pekerjaan</th>
                                <th>Pendidikan</th>
                                <th>Saldo</th>
                                <th>Riwayat Sebelumnya</th>
                            </tr>
                        </thead>
                        <tbody>
                            <% for (Customer m : seg.getMembers()) { %>
                            <tr>
                                <td><code><%= esc(m.getCustomerId()) %></code></td>
                                <td><%= m.getAge() %> th (<%= esc(m.getAgeGroup()) %>)</td>
                                <td><%= esc(m.getJob()) %></td>
                                <td><%= esc(m.getEducation()) %></td>
                                <td><%= String.format(Locale.US, "%,.0f", m.getBalance()) %></td>
                                <td><%= esc(m.getPreviousOutcome()) %></td>
                            </tr>
                            <% } %>
                        </tbody>
                    </table>
                </div>
            <% } %>
        </div>
        <% } %>
    <% } %>
</div>
<% } %>

<%@include file="/WEB-INF/includes/footer.jsp"%>
