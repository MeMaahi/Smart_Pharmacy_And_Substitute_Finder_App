package Pharmacy;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/medicines")
public class MedicineServlet extends HttpServlet {

    private final MedicineDAO medicineDAO = new MedicineDAO();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        // Require the user to log in before searching.
        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("userEmail") == null) {
            response.sendRedirect(
                request.getContextPath() + "/login");
            return;
        }

        // Read the search term from the URL.
        String keyword = request.getParameter("keyword");

        if (keyword != null && !keyword.trim().isEmpty()) {
            try {
                List<String[]> results =
                    medicineDAO.searchMedicines(keyword);

                // Send search results to the JSP page.
                request.setAttribute("medicines", results);
                request.setAttribute("keyword", keyword.trim());

            } catch (SQLException e) {
                throw new ServletException(
                    "Unable to search medicines in the database.", e);
            }
        }

        // Open the medicine search page.
        request.getRequestDispatcher(
            "/WEB-INF/views/medicines.jsp")
            .forward(request, response);
    }
}

