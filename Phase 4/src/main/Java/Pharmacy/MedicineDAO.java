package Pharmacy;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MedicineDAO {

    // Search medicines by name.
    public List<String[]> searchMedicines(String keyword)
            throws SQLException {

        List<String[]> medicines = new ArrayList<>();

        String sql = "SELECT id, name, composition, description "
                   + "FROM medicines "
                   + "WHERE name LIKE ? ORDER BY name";

        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            // Search for names containing the entered keyword.
            ps.setString(1, "%" + keyword.trim() + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String[] medicine = {
                        String.valueOf(rs.getLong("id")),
                        rs.getString("name"),
                        rs.getString("composition"),
                        rs.getString("description")
                    };

                    medicines.add(medicine);
                }
            }
        }

        return medicines;
    }

    // Find possible substitute entries for a medicine.
    public List<String[]> getSubstitutes(long medicineId)
            throws SQLException {

        List<String[]> substitutes = new ArrayList<>();

        String sql = "SELECT substitute_name, notes "
                   + "FROM medicine_substitutes "
                   + "WHERE medicine_id = ?";

        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, medicineId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String[] substitute = {
                        rs.getString("substitute_name"),
                        rs.getString("notes")
                    };

                    substitutes.add(substitute);
                }
            }
        }

        return substitutes;
    }
}
