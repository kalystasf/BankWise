<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="java.util.Set"%>
<%@page import="java.util.Locale"%>
<%@page import="model.Campaign"%>
<%@page import="model.Customer"%>
<%
    request.setAttribute("activeNav", "campaigns");
    request.setAttribute("pageTitle", "Penentuan Nasabah Target Kampanye");
    request.setAttribute("pageSubtitle", "Fitur 8: Memilih nasabah yang menjadi sasaran penawaran deposito berjangka");
%>
<%@include file="/WEB-INF/includes/header.jsp"%>
<%
    Campaign campaign = (Campaign) request.getAttribute("campaign");
    @SuppressWarnings("unchecked")
    List<Customer> candidates = (List<Customer>) request.getAttribute("candidateCustomers");
    @SuppressWarnings("unchecked")
    Set<String> existingTargetIds = (Set<String>) request.getAttribute("existingTargetIds");
    @SuppressWarnings("unchecked")
    List<String> availableJobs = (List<String>) request.getAttribute("availableJobs");
    Integer totalMatchObj = (Integer) request.getAttribute("totalMatchingCandidates");
    int totalMatching = totalMatchObj != null ? totalMatchObj : 0;
    String filterJob = (String) request.getAttribute("filterJob");
    String minAge = (String) request.getAttribute("minAge");
    String maxAge = (String) request.getAttribute("maxAge");
%>

<% if (campaign != null) { %>
<div class="workflow-tabs">
    <a href="<%= ctx %>/campaigns" class="btn btn-outline btn-sm">&larr; Daftar Kampanye</a>
    <a href="<%= ctx %>/campaigns?view=targets&campaignId=<%= esc(campaign.getCampaignId()) %>" class="btn btn-primary btn-sm">1. Pilih Target (<%= campaign.getTargetCustomers().size() %>)</a>
    <a href="<%= ctx %>/campaigns?view=predict&campaignId=<%= esc(campaign.getCampaignId()) %>" class="btn btn-outline btn-sm">2. Prediksi Minat</a>
    <a href="<%= ctx %>/campaigns?view=segments&campaignId=<%= esc(campaign.getCampaignId()) %>" class="btn btn-outline btn-sm">3. Segmentasi</a>
    <a href="<%= ctx %>/campaigns?view=outcomes&campaignId=<%= esc(campaign.getCampaignId()) %>" class="btn btn-outline btn-sm">4. Catat Hasil</a>
</div>

<div class="grid-2">
    <div class="card">
        <div class="card-header">
            <div class="card-title">Saring Kandidat Nasabah</div>
        </div>
        <form action="<%= ctx %>/campaigns" method="get">
            <input type="hidden" name="view" value="targets">
            <input type="hidden" name="campaignId" value="<%= esc(campaign.getCampaignId()) %>">
            <div class="form-group">
                <label class="form-label">Pekerjaan</label>
                <select name="filterJob" class="form-control">
                    <option value="ALL">-- Semua Pekerjaan --</option>
                    <% if (availableJobs != null) {
                        for (String j : availableJobs) { %>
                    <option value="<%= esc(j) %>" <%= j.equalsIgnoreCase(filterJob) ? "selected" : "" %>><%= esc(j) %></option>
                    <%  }
                    } %>
                </select>
            </div>
            <div class="grid-2" style="gap:0.75rem;">
                <div class="form-group">
                    <label class="form-label">Usia Min</label>
                    <input type="number" name="minAge" class="form-control" min="17" max="120" value="<%= minAge != null ? esc(minAge) : "" %>" placeholder="18">
                </div>
                <div class="form-group">
                    <label class="form-label">Usia Maks</label>
                    <input type="number" name="maxAge" class="form-control" min="17" max="120" value="<%= maxAge != null ? esc(maxAge) : "" %>" placeholder="70">
                </div>
            </div>
            <div style="display:flex; gap:0.5rem;">
                <button type="submit" class="btn btn-primary">Saring Kandidat</button>
                <a href="<%= ctx %>/campaigns?view=targets&campaignId=<%= esc(campaign.getCampaignId()) %>" class="btn btn-outline">Reset Filter</a>
            </div>
        </form>
    </div>

    <div class="card">
        <div class="card-header">
            <div class="card-title">Pilih Cepat dari Hasil Saringan (<%= totalMatching %> cocok)</div>
        </div>
        <p style="font-size:0.85rem; color:#475569; margin-bottom:0.85rem;">
            Kampanye <strong><%= esc(campaign.getNamaCampaign()) %></strong> saat ini memiliki
            <strong><%= campaign.getTargetCustomers().size() %></strong> nasabah target.
        </p>
        <form action="<%= ctx %>/campaigns" method="post">
            <input type="hidden" name="action" value="selectTargets">
            <input type="hidden" name="selectionMode" value="filtered">
            <input type="hidden" name="campaignId" value="<%= esc(campaign.getCampaignId()) %>">
            <input type="hidden" name="filterJob" value="<%= filterJob != null ? esc(filterJob) : "" %>">
            <input type="hidden" name="minAge" value="<%= minAge != null ? esc(minAge) : "" %>">
            <input type="hidden" name="maxAge" value="<%= maxAge != null ? esc(maxAge) : "" %>">
            <div class="form-group">
                <label class="form-label">Jumlah Maksimum Nasabah dari Hasil Filter</label>
                <input type="number" name="maxTargets" class="form-control" min="1" max="5000" value="<%= Math.min(totalMatching > 0 ? totalMatching : 50, 100) %>">
            </div>
            <button type="submit" class="btn btn-success btn-block" <%= totalMatching == 0 ? "disabled" : "" %>>
                Tetapkan Hasil Filter Sebagai Target Kampanye
            </button>
        </form>
    </div>
</div>

<div class="card">
    <form action="<%= ctx %>/campaigns" method="post">
        <input type="hidden" name="action" value="selectTargets">
        <input type="hidden" name="selectionMode" value="manual">
        <input type="hidden" name="campaignId" value="<%= esc(campaign.getCampaignId()) %>">

        <div class="card-header">
            <div class="card-title">Pilih Manual Nasabah Sasaran (100 Baris Pertama dari <%= totalMatching %>)</div>
            <div style="display:flex; gap:0.5rem;">
                <button type="button" class="btn btn-outline btn-sm" onclick="toggleAllBoxes(true)">Centang Semua</button>
                <button type="button" class="btn btn-outline btn-sm" onclick="toggleAllBoxes(false)">Hapus Centang</button>
                <button type="submit" class="btn btn-primary btn-sm">Simpan Pilihan Manual</button>
            </div>
        </div>

        <% if (candidates == null || candidates.isEmpty()) { %>
            <p style="font-size:0.9rem; color:#64748b;">Belum ada kandidat nasabah yang dapat dipilih.</p>
        <% } else { %>
            <div class="table-wrap" style="max-height:440px; overflow-y:auto;">
                <table class="data-table">
                    <thead>
                        <tr>
                            <th>Pilih</th>
                            <th>ID</th>
                            <th>Usia</th>
                            <th>Pekerjaan</th>
                            <th>Pendidikan</th>
                            <th>Saldo</th>
                            <th>KPR / Pinjaman</th>
                            <th>Riwayat Lalu</th>
                        </tr>
                    </thead>
                    <tbody>
                        <% for (Customer c : candidates) {
                            boolean checked = existingTargetIds != null && existingTargetIds.contains(c.getCustomerId());
                        %>
                        <tr>
                            <td>
                                <input type="checkbox" class="cust-check" name="customerIds"
                                       value="<%= esc(c.getCustomerId()) %>" <%= checked ? "checked" : "" %>>
                            </td>
                            <td><code><%= esc(c.getCustomerId()) %></code></td>
                            <td><%= c.getAge() %> th</td>
                            <td><%= esc(c.getJob()) %></td>
                            <td><%= esc(c.getEducation()) %></td>
                            <td><%= String.format(Locale.US, "%,.0f", c.getBalance()) %></td>
                            <td><%= c.isHasHousingLoan() ? "KPR" : "-" %> / <%= c.isHasPersonalLoan() ? "Personal" : "-" %></td>
                            <td><%= esc(c.getPreviousOutcome()) %></td>
                        </tr>
                        <% } %>
                    </tbody>
                </table>
            </div>
        <% } %>
    </form>
</div>

<script>
function toggleAllBoxes(state) {
    var boxes = document.querySelectorAll('.cust-check');
    for (var i = 0; i < boxes.length; i++) {
        boxes[i].checked = state;
    }
}
</script>
<% } %>

<%@include file="/WEB-INF/includes/footer.jsp"%>
