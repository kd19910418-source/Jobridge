package com.example.demo.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.demo.dao.ApplicationDao;
import com.example.demo.dao.ServiceUsageDao;
import com.example.demo.model.ServiceUsage;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ServiceUsageService {

    private final ApplicationDao applicationDao;
    private final ServiceUsageDao serviceUsageDao;

    // 申込者の利用履歴を取得
    public List<ServiceUsage> getServiceUsages(Integer applicantId) {

        try (Connection conn = applicationDao.getConnection()) {

            return serviceUsageDao.selectServiceUsages(conn, applicantId);

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "サービス利用履歴の取得に失敗しました", e);
        }
    }
    
    
    //登録処理
    public void registerServiceUsage(ServiceUsage usage) {

        try (Connection conn = applicationDao.getConnection()) {

            conn.setAutoCommit(false);

            try {
                serviceUsageDao.insertServiceUsage(conn, usage);
                conn.commit();

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }

        } catch (SQLException e) {
            throw new IllegalStateException("サービス利用実績の登録に失敗しました", e);
        }
    }
}