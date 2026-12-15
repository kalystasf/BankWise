<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="model.User"%>
<%@page import="model.MarketingStaff"%>
<%@page import="controller.BaseController"%>
<%!
    public String esc(Object value) {
        if (value == null) {
            return "";
        }
        String s = String.valueOf(value);
        StringBuilder out = new StringBuilder(s.length() + 16);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '&': out.append("&amp;"); break;
                case '<': out.append("&lt;"); break;
                case '>': out.append("&gt;"); break;
                case '"': out.append("&quot;"); break;
                case '\'': out.append("&#39;"); break;
                default: out.append(c);
            }
        }
        return out.toString();
    }
%>
<%
    String ctx = request.getContextPath();
    User navUser = (User) session.getAttribute(BaseController.SESSION_USER_KEY);
    if (navUser == null) {
        response.sendRedirect(ctx + "/auth");
        return;
    }
    String activeNav = (String) request.getAttribute("activeNav");
    if (activeNav == null) {
        activeNav = "";
    }
    String pageTitle = (String) request.getAttribute("pageTitle");
    if (pageTitle == null) {
        pageTitle = "BankWise";
    }
    String pageSubtitle = (String) request.getAttribute("pageSubtitle");
    String errCode = (String) request.getAttribute("errorCode");
    String errMsg = (String) request.getAttribute("errorMessage");
    String okMsg = (String) request.getAttribute("successMessage");
%>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><%= esc(pageTitle) %> | BankWise</title>
    <link rel="stylesheet" href="<%= ctx %>/assets/css/style.css">
</head>
<body data-context-path="<%= ctx %>">
<div class="app-shell">
    <aside class="sidebar">
        <div class="brand-box">
            <div class="brand-logo">BW</div>
            <div>
                <div class="brand-title">BankWise</div>
                <span class="brand-sub">Term Deposit Analytics</span>
            </div>
        </div>

        <div class="nav-section-label">Menu Utama</div>
        <ul class="nav-links">
            <li>
                <a href="<%= ctx %>/dashboard" class="<%= "dashboard".equals(activeNav) ? "active" : "" %>">
                    Dashboard
                </a>
            </li>

            <% if (navUser.hasAccess(User.FEATURE_MANAGE_USERS)) { %>
            <li>
                <a href="<%= ctx %>/users" class="<%= "users".equals(activeNav) ? "active" : "" %>">
                    Kelola Pengguna
                </a>
            </li>
            <% } %>

            <% if (navUser.hasAccess(User.FEATURE_IMPORT_DATASET)) { %>
            <li>
                <a href="<%= ctx %>/dataset" class="<%= "dataset".equals(activeNav) ? "active" : "" %>">
                    Import Dataset CSV
                </a>
            </li>
            <% } %>

            <% if (navUser.hasAccess(User.FEATURE_TRAIN_MODEL)) { %>
            <li>
                <a href="<%= ctx %>/models?page=latih" class="<%= "train".equals(activeNav) ? "active" : "" %>">
                    Pelatihan Model ML
                </a>
            </li>
            <li>
                <a href="<%= ctx %>/models?page=evaluasi" class="<%= "evaluasi".equals(activeNav) ? "active" : "" %>">
                    Evaluasi &amp; Komparasi
                </a>
            </li>
            <% } %>

            <% if (navUser.hasAccess(User.FEATURE_VIEW_CUSTOMERS)) { %>
            <li>
                <a href="<%= ctx %>/customers" class="<%= "customers".equals(activeNav) ? "active" : "" %>">
                    Data &amp; Filter Nasabah
                </a>
            </li>
            <% } %>

            <% if (navUser.hasAccess(User.FEATURE_CREATE_CAMPAIGN)) { %>
            <li>
                <a href="<%= ctx %>/campaigns" class="<%= "campaigns".equals(activeNav) ? "active" : "" %>">
                    Kampanye &amp; Prediksi
                </a>
            </li>
            <% } %>

            <% if (navUser.hasAccess(User.FEATURE_VIEW_REPORTS)) { %>
            <li>
                <a href="<%= ctx %>/reports" class="<%= "reports".equals(activeNav) ? "active" : "" %>">
                    Laporan Efektivitas
                </a>
            </li>
            <% } %>
        </ul>

        <div class="sidebar-footer">
            <div class="user-pill">
                <div class="user-pill-name"><%= esc(navUser.getNamaLengkap()) %></div>
                <div class="user-pill-role">
                    <%= esc(navUser.getRole()) %>
                    <% if (navUser instanceof MarketingStaff) { %>
                        &bull; <%= esc(((MarketingStaff) navUser).getDivisi()) %>
                    <% } %>
                </div>
            </div>
            <a href="<%= ctx %>/logout" class="btn btn-danger btn-block btn-sm">Keluar (Logout)</a>
        </div>
    </aside>

    <div class="main-area">
        <header class="topbar">
            <div>
                <h1><%= esc(pageTitle) %></h1>
                <% if (pageSubtitle != null && !pageSubtitle.isEmpty()) { %>
                    <div class="topbar-subtitle"><%= esc(pageSubtitle) %></div>
                <% } %>
            </div>
            <div>
                <span class="badge badge-primary">@<%= esc(navUser.getUsername()) %></span>
            </div>
        </header>

        <main class="content-wrap">
            <% if (errMsg != null && !errMsg.isEmpty()) { %>
            <div class="alert alert-error">
                <div>
                    <strong>[<%= esc(errCode != null ? errCode : "ERROR") %>]</strong>
                    <%= esc(errMsg) %>
                </div>
            </div>
            <% } %>

            <% if (okMsg != null && !okMsg.isEmpty()) { %>
            <div class="alert alert-success">
                <div><strong>Berhasil:</strong> <%= esc(okMsg) %></div>
            </div>
            <% } %>
