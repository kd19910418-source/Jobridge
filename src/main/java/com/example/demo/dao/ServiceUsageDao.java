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
}