<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Login | Smart Pharmacy</title>
    <style>
        /* Uses the same Lavender and Plum theme as registration. */
        body {
            font-family: Arial, sans-serif;
            background: #F4EEFF;
            color: #40364F;
            margin: 0;
            min-height: 100vh;
            display: flex;
            align-items: center;
            justify-content: center;
        }

        /* Creates a centered login card. */
        .card {
            background: white;
            padding: 30px;
            border-radius: 16px;
            width: 340px;
            max-width: calc(100% - 60px);
            box-shadow: 0 8px 28px #34234D20;
        }

        h1 { color: #34234D; text-align: center; }

        /* Styles the login form fields and button. */
        input, button {
            box-sizing: border-box;
            width: 100%;
            padding: 11px;
            margin-top: 12px;
            border-radius: 8px;
            font-size: 15px;
        }

        input { border: 1px solid #D8CBEA; }

        button {
            border: 0;
            background: #7954C8;
            color: white;
            cursor: pointer;
        }

        .error { color: #B42318; }
        .success { color: #267347; }
        .link { text-align: center; margin-top: 18px; }
        a { color: #7954C8; }
    </style>
</head>
<body>
    <main class="card">
        <h1>Welcome Back</h1>
        <p>Log in to Smart Pharmacy.</p>

        <!-- Shows a message after a failed login. -->
        <% if (request.getAttribute("error") != null) { %>
            <p class="error"><%= Pharmacy.HtmlUtil.escape(
                (String) request.getAttribute("error")) %></p>
        <% } %>

        <!-- Confirms that registration was successful. -->
        <% if ("1".equals(request.getParameter("registered"))) { %>
            <p class="success">Account created! Please log in.</p>
        <% } %>

        <!-- Confirms that the user has logged out. -->
        <% if ("1".equals(request.getParameter("logout"))) { %>
            <p class="success">You have logged out successfully.</p>
        <% } %>

        <!-- Sends login credentials to the LoginServlet using POST. -->
        <form action="<%= request.getContextPath() %>/login" method="post">
            <input type="email" name="email" placeholder="Email address"
                   required>

            <input type="password" name="password" placeholder="Password"
                   required>

            <button type="submit">Log In</button>
        </form>

        <p class="link">New user?
            <a href="<%= request.getContextPath() %>/signup">Create an account</a>
        </p>
    </main>
</body>
</html>
