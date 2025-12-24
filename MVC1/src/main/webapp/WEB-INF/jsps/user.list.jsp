<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.List" %>
<%@ page import="pk.edu.zab.model.UserModel" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>User Directory - ZAB University</title>

    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }

        body {
            font-family: "Inter", "Segoe UI", sans-serif;
            background: #f1f5f9;
            padding: 30px;
            color: #1e293b;
        }

        .container {
            max-width: 1200px;
            margin: auto;
        }

        /* Header */
        .header {
            background: white;
            padding: 25px 35px;
            border-radius: 14px;
            box-shadow: 0 6px 20px rgba(0,0,0,0.06);
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 30px;
        }

        .header h1 {
            font-size: 26px;
            font-weight: 700;
            color: #111827;
        }

        .header-actions a {
            padding: 9px 18px;
            border-radius: 8px;
            text-decoration: none;
            font-weight: 600;
            font-size: 14px;
            transition: 0.2s;
        }

        .btn {
            background: #6366f1;
            color: white;
        }

        .btn:hover {
            background: #4f46e5;
        }

        .btn-outline {
            background: #f8fafc;
            color: #334155;
            border: 1px solid #cbd5e1;
        }

        .btn-outline:hover {
            background: #e2e8f0;
        }

        /* Stats */
        .stats {
            display: flex;
            gap: 20px;
            flex-wrap: wrap;
            margin-bottom: 25px;
        }

        .stat-card {
            flex: 1;
            min-width: 250px;
            background: white;
            padding: 25px;
            border-radius: 14px;
            box-shadow: 0 5px 18px rgba(0,0,0,0.05);
        }

        .stat-card h3 {
            font-size: 14px;
            color: #64748b;
            margin-bottom: 8px;
        }

        .stat-card .number {
            font-size: 34px;
            font-weight: 700;
            color: #4f46e5;
        }

        /* Table */
        .table-container {
            background: white;
            border-radius: 14px;
            box-shadow: 0 5px 18px rgba(0,0,0,0.05);
            overflow-x: auto;
        }

        table {
            width: 100%;
            border-collapse: collapse;
            font-size: 15px;
        }

        thead {
            background: #f8fafc;
        }

        th, td {
            padding: 16px 20px;
            text-align: left;
        }

        th {
            color: #475569;
            font-size: 12px;
            text-transform: uppercase;
            letter-spacing: 0.5px;
            font-weight: 700;
        }

        tbody tr {
            border-top: 1px solid #e2e8f0;
            transition: 0.15s background;
        }

        tbody tr:hover {
            background: #f8fafc;
        }

        .user-id {
            color: #6366f1;
            font-weight: 700;
        }

        .email {
            color: #64748b;
        }

        .welcome-text {
            margin-bottom: 20px;
            font-size: 15px;
            color: #64748b;
        }

        .welcome-text strong {
            color: #111827;
        }

        /* No Data */
        .no-data {
            text-align: center;
            padding: 60px 20px;
            color: #94a3b8;
        }

        .no-data-icon {
            font-size: 50px;
            margin-bottom: 15px;
        }

        @media (max-width: 768px) {
            body { padding: 15px; }
            .header { flex-direction: column; gap: 12px; text-align: center; }
        }

    </style>
</head>

<body>

<div class="container">

    <!-- HEADER -->
    <div class="header">
        <h1>User Directory</h1>

        <div class="header-actions">
            <a href="${pageContext.request.contextPath}/user/setting" class="btn-outline">Settings</a>
            <a href="${pageContext.request.contextPath}/user/logout" class="btn">Logout</a>
        </div>
    </div>

    <%
        String userName = (String) session.getAttribute("UserName");
        List<UserModel> userList = (List<UserModel>) request.getAttribute("userList");
        int userCount = (userList != null) ? userList.size() : 0;
    %>

    <p class="welcome-text">
        Welcome, <strong><%= userName != null ? userName : "Guest" %></strong> — here are all registered users.
    </p>

    <!-- STATS -->
    <div class="stats">
        <div class="stat-card">
            <h3>Total Registered Users</h3>
            <div class="number"><%= userCount %></div>
        </div>
    </div>

    <!-- TABLE -->
    <div class="table-container">
        <% if (userList != null && !userList.isEmpty()) { %>
        <table>
            <thead>
            <tr>
                <th>ID</th>
                <th>Username</th>
                <th>Email</th>
                <th>Full Name</th>
            </tr>
            </thead>

            <tbody>
            <% for (UserModel user : userList) { %>
            <tr>
                <td class="user-id">#<%= user.getId() %></td>
                <td><%= user.getUsername() %></td>
                <td class="email"><%= user.getEmail() %></td>
                <td><%= user.getFname() != null ? user.getFname() : "-" %></td>
            </tr>
            <% } %>
            </tbody>
        </table>

        <% } else { %>
        <div class="no-data">
            <div class="no-data-icon">📭</div>
            <h3>No Users Found</h3>
            <p>There are currently no registered users.</p>
        </div>
        <% } %>
    </div>

</div>

</body>
</html>
