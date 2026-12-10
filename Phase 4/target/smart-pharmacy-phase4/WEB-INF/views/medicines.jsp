<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="Pharmacy.MedicineDAO" %>
<%@ page import="java.sql.SQLException" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Search Medicine | Smart Pharmacy</title>
    <style>
        body {
            font-family: Arial, sans-serif;
            background: #f5efff;
            color: #38254d;
            margin: 0;
            padding: 30px;
        }
        .container {
            max-width: 850px;
            margin: auto;
            background: white;
            padding: 25px;
            border-radius: 14px;
        }
        h1 { color: #7040a0; }
        input, button {
            padding: 12px;
            border-radius: 7px;
            font-size: 16px;
        }
        input {
            width: 65%;
            border: 1px solid #c9b5df;
        }
        button {
            background: #7040a0;
            color: white;
            border: none;
            cursor: pointer;
        }
        .medicine {
            margin-top: 20px;
            padding: 18px;
            border: 1px solid #e0d2ef;
            border-radius: 10px;
        }
        .muted { color: #6b6076; }
        a { color: #7040a0; }
    </style>
</head>
<body>
<div class="container">
    <h1>Search Medicine</h1>
    <p>Search for a medicine by its name.</p>

    <form method="get"
          action="<%= request.getContextPath() %>/medicines">
        <input type="text"
               name="keyword"
               placeholder="Enter medicine name"
               value="<%= request.getAttribute("keyword") == null
                   ? "" : request.getAttribute("keyword") %>"
               required>
        <button type="submit">Search</button>
    </form>

    <%
        List<String[]> results =
            (List<String[]>) request.getAttribute("medicines");

        String keyword = (String) request.getAttribute("keyword");

        if (keyword != null) {
            if (results != null && !results.isEmpty()) {
                for (String[] medicine : results) {
    %>
        <div class="medicine">
            <h2><%= escape(medicine[1]) %></h2>
            <p><strong>Composition:</strong>
               <%= escape(medicine[2]) %></p>
            <p><strong>Description:</strong>
               <%= escape(medicine[3]) %></p>

            <h3>Possible substitutes</h3>
            <%
                try {
                    List<String[]> substitutes =
                        new MedicineDAO().getSubstitutes(
                            Long.parseLong(medicine[0]));

                    if (substitutes.isEmpty()) {
            %>
                <p class="muted">No substitute entries found.</p>
            <%
                    } else {
                        for (String[] sub : substitutes) {
            %>
                <p><strong><%= escape(sub[0]) %></strong></p>
                <p class="muted"><%= escape(sub[1]) %></p>
            <%
                        }
                    }
                } catch (SQLException e) {
            %>
                <p class="muted">
                    Unable to load substitute entries.
                </p>
            <%
                    application.log(
                        "Unable to load medicine substitutes", e);
                }
            %>
        </div>
    <%
                }
            } else {
    %>
        <p>No medicines found matching your search.</p>
    <%
            }
        }
    %>

    <p><a href="<%= request.getContextPath() %>/dashboard">
        Back to Dashboard</a></p>
</div>
</body>
</html>

<%!
    // Escape database text before displaying it in HTML.
    private String escape(String value) {
        if (value == null) return "Not available";
        return value.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#39;");
    }
%>
