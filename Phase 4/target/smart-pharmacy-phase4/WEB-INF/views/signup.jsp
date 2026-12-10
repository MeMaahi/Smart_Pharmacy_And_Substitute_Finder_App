<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Sign Up | Smart Pharmacy</title>
    <style>
        /* Gives the registration page a Lavender and Plum theme. */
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

        /* Styles the main registration card. */
        .card {
            background: white;
            padding: 30px;
            border-radius: 16px;
            width: 340px;
            max-width: calc(100% - 60px);
            box-shadow: 0 8px 28px #34234D20;
        }

        h1 { color: #34234D; text-align: center; }

        /* Makes every form field consistent. */
        input, button {
            box-sizing: border-box;
            width: 100%;
            padding: 11px;
            margin-top: 10px;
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
        .link { text-align: center; margin-top: 18px; }
        a { color: #7954C8; }
    </style>
</head>
<body>
    <main class="card">
        <h1>Smart Pharmacy</h1>
        <p>Create your account to get started.</p>

        <!-- Displays server-side validation errors safely. -->
        <% if (request.getAttribute("error") != null) { %>
            <p class="error"><%= Pharmacy.HtmlUtil.escape(
                (String) request.getAttribute("error")) %></p>
        <% } %>

        <!-- Sends registration data to the RegisterServlet using POST. -->
        <form action="<%= request.getContextPath() %>/signup" method="post">
            <input type="text" name="name" placeholder="Full name"
                   minlength="2" required>

            <input type="tel" name="phone" placeholder="Phone number"
                   pattern="[+]?[0-9]{10,15}" required>

            <input type="email" name="email" placeholder="Email address"
                   required>

            <input type="password" name="password" placeholder="Password"
                   minlength="8" required>

            <button type="submit">Create Account</button>
        </form>

        <p class="link">Already registered?
            <a href="<%= request.getContextPath() %>/login">Log in</a>
        </p>
    </main>
</body>
</html>
