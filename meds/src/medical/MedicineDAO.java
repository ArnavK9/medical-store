package medical;

import java.sql.*;
import java.util.*;

public class MedicineDAO {

    public List<Medicine> getAll() throws SQLException {
        List<Medicine> list = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             ResultSet rs = c.createStatement().executeQuery("SELECT * FROM medicines ORDER BY name")) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public void add(Medicine m) throws SQLException {
        String sql = "INSERT INTO medicines(name,company,category,quantity,price,expiry_date) VALUES(?,?,?,?,?,?)";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, m.name); ps.setString(2, m.company); ps.setString(3, m.category);
            ps.setInt(4, m.quantity); ps.setDouble(5, m.price); ps.setString(6, m.expiry);
            ps.executeUpdate();
        }
    }

    public void update(Medicine m) throws SQLException {
        String sql = "UPDATE medicines SET name=?,company=?,category=?,quantity=?,price=?,expiry_date=? WHERE id=?";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, m.name); ps.setString(2, m.company); ps.setString(3, m.category);
            ps.setInt(4, m.quantity); ps.setDouble(5, m.price); ps.setString(6, m.expiry);
            ps.setInt(7, m.id); ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM medicines WHERE id=?")) {
            ps.setInt(1, id); ps.executeUpdate();
        }
    }

    public void sell(int id, String name, int qty, double total) throws SQLException {
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            PreparedStatement ps1 = c.prepareStatement("UPDATE medicines SET quantity=quantity-? WHERE id=?");
            ps1.setInt(1, qty); ps1.setInt(2, id); ps1.executeUpdate();
            PreparedStatement ps2 = c.prepareStatement(
                "INSERT INTO sales(medicine_id,medicine_name,quantity_sold,total_price) VALUES(?,?,?,?)");
            ps2.setInt(1, id); ps2.setString(2, name); ps2.setInt(3, qty); ps2.setDouble(4, total);
            ps2.executeUpdate();
            c.commit();
        }
    }

    private Medicine map(ResultSet rs) throws SQLException {
        return new Medicine(rs.getInt("id"), rs.getString("name"), rs.getString("company"),
            rs.getString("category"), rs.getInt("quantity"), rs.getDouble("price"), rs.getString("expiry_date"));
    }
}
