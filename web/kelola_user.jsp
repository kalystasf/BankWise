<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%
    request.setAttribute("activeNav", "users");
    request.setAttribute("pageTitle", "Kelola Akun Pengguna");
    request.setAttribute("pageSubtitle", "Fitur 2: Tambah dan hapus akun pengguna dengan role Admin maupun Marketing Staff");
%>
<%@include file="/WEB-INF/includes/header.jsp"%>
<%
    @SuppressWarnings("unchecked")
    List<User> users = (List<User>) request.getAttribute("users");
%>

<div class="grid-2">
    <div class="card">
        <div class="card-header">
            <div class="card-title">Tambah Akun Pengguna Baru</div>
        </div>
        <form action="<%= ctx %>/users" method="post">
            <input type="hidden" name="action" value="add">
            <div class="form-group">
                <label class="form-label">User ID (Opsional, otomatis jika dikosongkan)</label>
                <input type="text" name="userId" class="form-control" maxlength="20" placeholder="Contoh: STF-002">
            </div>
            <div class="form-group">
                <label class="form-label">Username *</label>
                <input type="text" name="username" class="form-control" maxlength="50" required placeholder="Contoh: rina_mkt">
            </div>
            <div class="form-group">
                <label class="form-label">Password * (Minimal 4 karakter)</label>
                <input type="password" name="password" class="form-control" minlength="4" required placeholder="Minimal 4 karakter">
            </div>
            <div class="form-group">
                <label class="form-label">Nama Lengkap *</label>
                <input type="text" name="namaLengkap" class="form-control" maxlength="100" required placeholder="Contoh: Rina Kartika">
            </div>
            <div class="form-group">
                <label class="form-label">Role Pengguna *</label>
                <select name="role" id="roleSelect" class="form-control" onchange="toggleDivisiField()">
                    <option value="MARKETING_STAFF">Marketing Staff</option>
                    <option value="ADMIN">Admin</option>
                </select>
            </div>
            <div class="form-group" id="divisiGroup">
                <label class="form-label">Divisi (Khusus Marketing Staff) *</label>
                <input type="text" name="divisi" id="divisiInput" class="form-control" maxlength="50" value="Retail & Deposito">
            </div>
            <button type="submit" class="btn btn-primary btn-block">Simpan Akun Pengguna</button>
        </form>
    </div>

    <div class="card">
        <div class="card-header">
            <div class="card-title">Daftar Akun Terdaftar (<%= users != null ? users.size() : 0 %>)</div>
        </div>
        <div class="table-wrap">
            <table class="data-table">
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Username</th>
                        <th>Nama Lengkap</th>
                        <th>Role / Divisi</th>
                        <th>Aksi</th>
                    </tr>
                </thead>
                <tbody>
                    <% if (users != null) {
                        for (User u : users) { %>
                    <tr>
                        <td><code><%= esc(u.getUserId()) %></code></td>
                        <td><strong><%= esc(u.getUsername()) %></strong></td>
                        <td><%= esc(u.getNamaLengkap()) %></td>
                        <td>
                            <span class="badge <%= "ADMIN".equals(u.getRole()) ? "badge-primary" : "badge-high" %>">
                                <%= esc(u.getRole()) %>
                            </span>
                            <% if (u instanceof MarketingStaff) { %>
                                <div style="font-size:0.78rem; color:#64748b; margin-top:0.2rem;">
                                    <%= esc(((MarketingStaff) u).getDivisi()) %>
                                </div>
                            <% } %>
                        </td>
                        <td>
                            <% if (!u.getUserId().equals(navUser.getUserId())) { %>
                            <form action="<%= ctx %>/users" method="post" style="display:inline;"
                                  onsubmit="return confirm('Hapus akun pengguna <%= esc(u.getUsername()) %>?');">
                                <input type="hidden" name="action" value="delete">
                                <input type="hidden" name="userId" value="<%= esc(u.getUserId()) %>">
                                <button type="submit" class="btn btn-danger btn-sm">Hapus</button>
                            </form>
                            <% } else { %>
                                <span class="badge badge-neutral">Aktif</span>
                            <% } %>
                        </td>
                    </tr>
                    <%  }
                    } %>
                </tbody>
            </table>
        </div>
    </div>
</div>

<script>
function toggleDivisiField() {
    var role = document.getElementById('roleSelect').value;
    var group = document.getElementById('divisiGroup');
    var input = document.getElementById('divisiInput');
    if (role === 'ADMIN') {
        group.style.display = 'none';
        input.required = false;
    } else {
        group.style.display = 'block';
        input.required = true;
    }
}
toggleDivisiField();
</script>

<%@include file="/WEB-INF/includes/footer.jsp"%>
