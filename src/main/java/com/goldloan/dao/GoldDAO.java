package com.goldloan.dao;

import com.goldloan.model.GoldDetail;
import com.goldloan.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class GoldDAO {

    public List<GoldDetail> findAll(String search, String status, Integer customerId) throws SQLException {
        List<GoldDetail> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT g.*, c.customer_code, c.full_name AS customer_name " +
            "FROM gold_details g " +
            "JOIN customers c ON g.customer_id = c.customer_id " +
            "WHERE 1=1 "
        );
        List<Object> params = new ArrayList<>();
        if (search != null && !search.trim().isEmpty()) {
            sql.append("AND (g.gold_code LIKE ? OR g.item_type LIKE ? OR g.description LIKE ? OR c.full_name LIKE ? OR c.customer_code LIKE ?) ");
            String p = "%" + search.trim() + "%";
            params.add(p);
            params.add(p);
            params.add(p);
            params.add(p);
            params.add(p);
        }
        if (status != null && !status.trim().isEmpty() && !"ALL".equalsIgnoreCase(status.trim())) {
            sql.append("AND g.status = ? ");
            params.add(status.trim().toUpperCase());
        }
        if (customerId != null && customerId > 0) {
            sql.append("AND g.customer_id = ? ");
            params.add(customerId);
        }
        sql.append("ORDER BY g.gold_id DESC");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<GoldDetail> findAvailableByCustomerId(int customerId) throws SQLException {
        List<GoldDetail> list = new ArrayList<>();
        String sql = "SELECT g.*, c.customer_code, c.full_name AS customer_name " +
                     "FROM gold_details g " +
                     "JOIN customers c ON g.customer_id = c.customer_id " +
                     "WHERE g.customer_id = ? AND g.status = 'AVAILABLE' " +
                     "ORDER BY g.gold_id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<GoldDetail> findByLoanId(int loanId) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            return findByLoanId(conn, loanId);
        }
    }

    public List<GoldDetail> findByLoanId(Connection conn, int loanId) throws SQLException {
        List<GoldDetail> list = new ArrayList<>();
        String sql = "SELECT g.*, c.customer_code, c.full_name AS customer_name " +
                     "FROM gold_details g " +
                     "JOIN customers c ON g.customer_id = c.customer_id " +
                     "JOIN loan_gold_items lgi ON g.gold_id = lgi.gold_id " +
                     "WHERE lgi.loan_id = ? ORDER BY g.gold_id ASC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, loanId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public GoldDetail findById(int goldId) throws SQLException {
        String sql = "SELECT g.*, c.customer_code, c.full_name AS customer_name " +
                     "FROM gold_details g JOIN customers c ON g.customer_id = c.customer_id " +
                     "WHERE g.gold_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, goldId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public GoldDetail findByIdForUpdate(Connection conn, int goldId) throws SQLException {
        String sql = "SELECT g.*, c.customer_code, c.full_name AS customer_name " +
                     "FROM gold_details g JOIN customers c ON g.customer_id = c.customer_id " +
                     "WHERE g.gold_id = ? FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, goldId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public boolean isLinkedToLoan(int goldId) throws SQLException {
        String sql = "SELECT 1 FROM loan_gold_items WHERE gold_id = ? LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, goldId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public String generateNextGoldCode(Connection conn) throws SQLException {
        String sql = "SELECT COALESCE(MAX(gold_id), 0) + 2001 AS next_num FROM gold_details";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return "GLD-" + rs.getInt("next_num");
            }
        }
        return "GLD-2001";
    }

    public int insert(GoldDetail g) throws SQLException {
        String sql = "INSERT INTO gold_details (gold_code, customer_id, item_type, description, gross_weight, net_weight, " +
                     "purity_carats, purity_percentage, market_price_per_gram, estimated_value, pledge_date, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection()) {
            String code = generateNextGoldCode(conn);
            g.setGoldCode(code);
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, code);
                ps.setInt(2, g.getCustomerId());
                ps.setString(3, g.getItemType());
                ps.setString(4, g.getDescription());
                ps.setBigDecimal(5, g.getGrossWeight());
                ps.setBigDecimal(6, g.getNetWeight());
                ps.setInt(7, g.getPurityCarats());
                ps.setBigDecimal(8, g.getPurityPercentage());
                ps.setBigDecimal(9, g.getMarketPricePerGram());
                ps.setBigDecimal(10, g.getEstimatedValue());
                ps.setDate(11, g.getPledgeDate());
                ps.setString(12, g.getStatus() != null ? g.getStatus() : "AVAILABLE");
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        int id = keys.getInt(1);
                        g.setGoldId(id);
                        return id;
                    }
                }
            }
        }
        return 0;
    }

    public boolean update(GoldDetail g) throws SQLException {
        String sql = "UPDATE gold_details SET item_type = ?, description = ?, gross_weight = ?, net_weight = ?, " +
                     "purity_carats = ?, purity_percentage = ?, market_price_per_gram = ?, estimated_value = ?, pledge_date = ? " +
                     "WHERE gold_id = ? AND status = 'AVAILABLE'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, g.getItemType());
            ps.setString(2, g.getDescription());
            ps.setBigDecimal(3, g.getGrossWeight());
            ps.setBigDecimal(4, g.getNetWeight());
            ps.setInt(5, g.getPurityCarats());
            ps.setBigDecimal(6, g.getPurityPercentage());
            ps.setBigDecimal(7, g.getMarketPricePerGram());
            ps.setBigDecimal(8, g.getEstimatedValue());
            ps.setDate(9, g.getPledgeDate());
            ps.setInt(10, g.getGoldId());
            return ps.executeUpdate() > 0;
        }
    }

    public void updateStatus(Connection conn, int goldId, String status) throws SQLException {
        String sql = "UPDATE gold_details SET status = ? WHERE gold_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, goldId);
            ps.executeUpdate();
        }
    }

    public boolean delete(int goldId) throws SQLException {
        String sql = "DELETE FROM gold_details WHERE gold_id = ? AND status = 'AVAILABLE'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, goldId);
            return ps.executeUpdate() > 0;
        }
    }

    private GoldDetail mapRow(ResultSet rs) throws SQLException {
        GoldDetail g = new GoldDetail();
        g.setGoldId(rs.getInt("gold_id"));
        g.setGoldCode(rs.getString("gold_code"));
        g.setCustomerId(rs.getInt("customer_id"));
        g.setCustomerCode(rs.getString("customer_code"));
        g.setCustomerName(rs.getString("customer_name"));
        g.setItemType(rs.getString("item_type"));
        g.setDescription(rs.getString("description"));
        g.setGrossWeight(rs.getBigDecimal("gross_weight"));
        g.setNetWeight(rs.getBigDecimal("net_weight"));
        g.setPurityCarats(rs.getInt("purity_carats"));
        g.setPurityPercentage(rs.getBigDecimal("purity_percentage"));
        g.setMarketPricePerGram(rs.getBigDecimal("market_price_per_gram"));
        g.setEstimatedValue(rs.getBigDecimal("estimated_value"));
        g.setPledgeDate(rs.getDate("pledge_date"));
        g.setStatus(rs.getString("status"));
        g.setCreatedAt(rs.getTimestamp("created_at"));
        g.setUpdatedAt(rs.getTimestamp("updated_at"));
        return g;
    }
}
