package com.example.demo.service;

import java.sql.Connection;
import java.sql.SQLException;

import org.springframework.stereotype.Service;

import com.example.demo.dao.ApplicationDao;
import com.example.demo.form.ApplicationForm;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ApplicationService {

	private final ApplicationDao dao;

	// 申込登録処理
	public void registerApplication(ApplicationForm form) {

		try (Connection conn = dao.getConnection()) {

			// ① 申込者情報を登録してIDを取得
			int applicantId = dao.insertApplicant(conn, form);

			// ② 申込情報を登録
			int result = dao.insertApplication(conn, form, applicantId);

			System.out.println(
					result + "件追加しました");

		} catch (SQLException e) {

			throw new IllegalStateException(
					"申込情報の登録に失敗しました", e);
		}
	}
}