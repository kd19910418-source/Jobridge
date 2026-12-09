package com.example.demo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Repository;

import com.example.demo.model.ServiceUsage;

@Repository
public class ServiceUsageDao {

    // 申込者IDから利用履歴を取得
    public List<ServiceUsage> selectServiceUsages(
            Connection conn, Integer applicantId) throws SQLException {

        String sql = "SELECT "
                + "usage_id, "
                + "applicant_id, "
                + "usage_start_date, "
                + "usage_end_date "
                + "FROM service_usages "
                + "WHERE applicant_id = ? "
                + "ORDER BY usage_start_date DESC";

        try (PreparedStatement pStmt = conn.prepareStatement(sql)) {

            pStmt.setInt(1, applicantId);

            try (ResultSet rs = pStmt.executeQuery()) {

                List<ServiceUsage> list = new ArrayList<>();

                while (rs.next()) {

                    ServiceUsage usage = new ServiceUsage();

                    usage.setUsageId(rs.getInt("usage_id"));
                    usage.setApplicantId(rs.getInt("applicant_id"));
                    usage.setUsageStartDate(
                            rs.getDate("usage_start_date").toLocalDate());

                    usage.setUsageEndDate(
                            rs.getDate("usage_end_date") != null
                                    ? rs.getDate("usage_end_date").toLocalDate()
                                    : null);

                    list.add(usage);
                }

                return list;
            }
        }
    }
    
    
    // 利用履歴を登録
    public int insertServiceUsage(Connection conn, ServiceUsage usage) throws SQLException {

        String sql = """
                INSERT INTO service_usages (
                    applicant_id,
                    usage_start_date,
                    usage_end_date
                ) VALUES (?, ?, ?)
                """;

        try (PreparedStatement pStmt = conn.prepareStatement(sql)) {

            pStmt.setInt(1, usage.getApplicantId());
            pStmt.setDate(2, java.sql.Date.valueOf(usage.getUsageStartDate()));

            if (usage.getUsageEndDate() != null) {
                pStmt.setDate(3, java.sql.Date.valueOf(usage.getUsageEndDate()));
            } else {
                pStmt.setNull(3, java.sql.Types.DATE);
            }

            return pStmt.executeUpdate();
        }
    }
    
    
    // 利用履歴を更新
    public int updateServiceUsage(Connection conn, ServiceUsage usage) throws SQLException {

        String sql = """
                UPDATE service_usages
                SET usage_start_date = ?,
                    usage_end_date = ?
                WHERE usage_id = ?
                """;

        try (PreparedStatement pStmt = conn.prepareStatement(sql)) {

            pStmt.setDate(1, java.sql.Date.valueOf(usage.getUsageStartDate()));

            if (usage.getUsageEndDate() != null) {
                pStmt.setDate(2, java.sql.Date.valueOf(usage.getUsageEndDate()));
            } else {
                pStmt.setNull(2, java.sql.Types.DATE);
            }

            pStmt.setInt(3, usage.getUsageId());

            return pStmt.executeUpdate();
        }
    }
    
    
    // 利用履歴IDから利用履歴を削除
    public int deleteServiceUsage(Connection conn, Integer usageId) throws SQLException {

        String sql = "DELETE FROM service_usages WHERE usage_id = ?";

        try (PreparedStatement pStmt = conn.prepareStatement(sql)) {

            pStmt.setInt(1, usageId);

            return pStmt.executeUpdate();
        }
    }
    
    
    // 利用履歴IDから利用履歴を1件取得
    public ServiceUsage selectServiceUsage(Connection conn, Integer usageId) throws SQLException {

        String sql = """
                SELECT usage_id, applicant_id, usage_start_date, usage_end_date
                FROM service_usages
                WHERE usage_id = ?
                """;

        try (PreparedStatement pStmt = conn.prepareStatement(sql)) {

            pStmt.setInt(1, usageId);

            try (ResultSet rs = pStmt.executeQuery()) {

                if (rs.next()) {
                    ServiceUsage usage = new ServiceUsage();

                    usage.setUsageId(rs.getInt("usage_id"));
                    usage.setApplicantId(rs.getInt("applicant_id"));
                    usage.setUsageStartDate(rs.getDate("usage_start_date").toLocalDate());

                    usage.setUsageEndDate(
                        rs.getDate("usage_end_date") != null
                            ? rs.getDate("usage_end_date").toLocalDate()
                            : null
                    );

                    return usage;
                }

                return null;
            }
        }
    }
}