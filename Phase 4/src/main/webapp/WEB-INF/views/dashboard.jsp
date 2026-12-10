<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="Pharmacy.Account" %>
<%
    // Gets the account supplied by DashboardServlet.
    Account account = (Account) request.getAttribute("account");

    // Blocks direct access if the Servlet did not provide an account.
    if (account == null) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Dashboard | Smart Pharmacy</title>
    <style>
        /* Applies the project's Lavender and Plum colors. */
        body {
            font-family: Arial, sans-serif;
            background: #F4EEFF;
            color: #40364F;
            margin: 0;
            padding: 30px;
        }

        /* Centers the dashboard content inside a card. */
        .card {
            max-width: 600px;
            margin: 40px auto;
            padding: 30px;
            background: white;
            border-radius: 16px;
            box-shadow: 0 8px 28px #34234D20;
        }

        h1 { color: #34234D; }

        /* Separates each profile detail. */
        .detail {
            padding: 12px 0;
            border-bottom: 1px solid #E9E0F5;
        }

        /* Styles the logout button. */
        button {
            margin-top: 20px;
            padding: 11px 18px;
            background: #7954C8;
            color: white;
            border: 0;
            border-radius: 8px;
            cursor: pointer;
        }

        
    .search-link {
        display: inline-block;
        padding: 11px 18px;
        background: #7954C8;
        color: white;
        text-decoration: none;
        border-radius: 8px;
    }

    .search-link:hover {
    background: #6040A8;
    }

    </style>
</head>
<body>
    <main class="card">
        <h1>Smart Pharmacy Dashboard</h1>

        <!-- Displays the logged-in user's name safely. -->
        <p>Welcome, <strong><%= Pharmacy.HtmlUtil.escape(
            account.getName()) %></strong>!</p>

        <h2>Your Account Details</h2>

        <!-- Displays profile information after escaping HTML characters. -->
        <div class="detail">
            <strong>Name:</strong>
            <%= Pharmacy.HtmlUtil.escape(account.getName()) %>
        </div>

        <div class="detail">
            <strong>Phone:</strong>
            <%= Pharmacy.HtmlUtil.escape(account.getPhone()) %>
        </div>

        <div class="detail">
            <strong>Email:</strong>
            <%= Pharmacy.HtmlUtil.escape(account.getEmail()) %>
        </div>

        
      <!-- Link to the medicine search page. -->
        <p>
           <a class="search-link"
           href="<%= request.getContextPath() %>/medicines">
           Search Medicine
           </a>
        </p>


        <!-- Sends a POST request so logout invalidates the session. -->
        <form action="<%= request.getContextPath() %>/logout" method="post">
            <button type="submit">Log Out</button>
        </form>
    </main>
</body>
</html>
