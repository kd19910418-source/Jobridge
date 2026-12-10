package com.example.demo.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.demo.dao.ApplicationDao;
import com.example.demo.form.ApplicationEditForm;
import com.example.demo.form.ApplicationForm;
import com.example.demo.model.ApplicationDetailDto;
import com.example.demo.model.ApplicationListDto;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ApplicationService {

	private final ApplicationDao dao;

	// 申込登録処理
	public void registerApplication(ApplicationForm form) {

		try (Connection conn = dao.getConnection()) {

			//自動コミットモードの解除
			conn.setAutoCommit(false);

			try {

				// ① 申込者情報を登録してIDを取得
				int applicantId = dao.insertApplicant(conn, form);

				// ② 申込情報を登録
				int result = dao.insertApplication(conn, form, applicantId);

				//データベースへの変更を確定
				conn.commit();

			} catch (Exception e) {
				//エラー出たらロールバック
				conn.rollback();
				throw e;
			}
		} catch (SQLException e) {
			throw new IllegalStateException("申込情報の登録に失敗しました", e);
		}
	}

	// 申込リスト取得（検索条件なし）
	public List<ApplicationListDto> getApplicationList() {

		return getApplicationList(null, null, null);
	}

	// 申込リスト取得（検索条件あり）
	public List<ApplicationListDto> getApplicationList(
			String name,
			String requestType,
			String status) {

		try (Connection conn = dao.getConnection()) {

			return dao.selectApplicationList(
					conn, name, requestType, status);

		} catch (SQLException e) {

			throw new IllegalStateException(
					"申込リストの取得に失敗しました", e);
		}
	}

	//申込詳細取得
	public ApplicationDetailDto getApplicationDetail(Integer id) {

		try (Connection conn = dao.getConnection()) {
			return dao.selectApplicationDetail(conn, id);

		} catch (SQLException e) {
			throw new IllegalStateException("詳細情報の取得に失敗しました", e);
		}
	}

	//編集結果反映
	public void updateApplication(ApplicationEditForm form) {

		try (Connection conn = dao.getConnection()) {

			//自動コミットモードの解除
			conn.setAutoCommit(false);

			try {

				dao.updateApplicant(conn, form);
				dao.updateApplication(conn, form);

				//データベースへの変更を確定
				conn.commit();

			} catch (Exception e) {

				//エラー出たらロールバック
				conn.rollback();
				throw e;

			}

		} catch (SQLException e) {

			throw new IllegalStateException("情報の更新に失敗しました", e);

		}

	}

	// 申込情報削除
	public void deleteApplication(Integer applicationId) {

		try (Connection conn = dao.getConnection()) {

			// 自動コミットモードの解除
			conn.setAutoCommit(false);

			try {

				// 申込情報を削除
				dao.deleteApplication(conn, applicationId);

				// データベースへの変更を確定
				conn.commit();

			} catch (Exception e) {

				// エラーが出たらロールバック
				conn.rollback();
				throw e;

			}

		} catch (SQLException e) {

			throw new IllegalStateException("申込情報の削除に失敗しました", e);

		}
	}
}