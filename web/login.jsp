<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%
    String ctx = request.getContextPath();
    String errCode = (String) request.getAttribute("errorCode");
    String errMsg = (String) request.getAttribute("errorMessage");
    String enteredUsername = (String) request.getAttribute("enteredUsername");
    if (enteredUsername == null) {
        enteredUsername = "";
    }
%>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Login | BankWise</title>
    <link rel="stylesheet" href="<%= ctx %>/assets/css/style.css">
</head>
<body class="login-page">
    <div class="login-card">
        <div style="display:flex; align-items:center; gap:0.8rem; margin-bottom:1.5rem;">
            <div class="brand-logo" style="width:46px; height:46px; font-size:1.25rem;">BW</div>
            <div>
                <h1 style="font-size:1.45rem; color:#0f172a;">BankWise</h1>
                <p style="font-size:0.83rem; color:#64748b;">Sistem Prediksi &amp; Kampanye Deposito Berjangka</p>
            </div>
        </div>

        <% if (errMsg != null && !errMsg.isEmpty()) { %>
        <div class="alert alert-error">
            <div><strong>[<%= errCode != null ? errCode : "AUTH_ERROR" %>]</strong> <%= errMsg %></div>
        </div>
        <% } %>

        <form action="<%= ctx %>/auth" method="post">
            <div class="form-group">
                <label class="form-label" for="username">Username</label>
                <input type="text" id="username" name="username" class="form-control"
                       value="<%= enteredUsername.replace("\"", "&quot;") %>"
                       placeholder="Masukkan username" required autofocus>
            </div>
            <div class="form-group">
                <label class="form-label" for="password">Password</label>
                <input type="password" id="password" name="password" class="form-control"
                       placeholder="Masukkan password" required>
            </div>
            <button type="submit" class="btn btn-primary btn-block" style="margin-top:0.5rem; padding:0.75rem;">
                Masuk ke Sistem
            </button>
        </form>

        <div style="margin-top:1.5rem; padding-top:1.1rem; border-top:1px solid #e2e8f0; font-size:0.8rem; color:#64748b;">
            <strong> Peran Pengguna Sistem:</strong>
            <div style="margin-top:0.35rem;">
                &bull; <strong>Admin</strong>: Kelola akun, import dataset CSV, pelatihan &amp; evaluasi model.<br>
                &bull; <strong>Marketing Staff</strong>: Buat kampanye, pilih target, jalankan prediksi, segmentasi &amp; catat hasil.
            </div>
        </div>
    </div>
</body>
</html>
