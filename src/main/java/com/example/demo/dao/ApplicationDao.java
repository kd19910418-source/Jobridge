package com.example.demo.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Repository;

import com.example.demo.form.ApplicationEditForm;
import com.example.demo.form.ApplicationForm;
import com.example.demo.model.ApplicationDetailDto;
import com.example.demo.model.ApplicationListDto;

@Repository
public class ApplicationDao {

	private static final String JDBC_URL = "jdbc:mysql://localhost:3306/jobridge_db";
	private static final String DB_USER = "root";
	private static final String DB_PASS = "root";

	// DB接続
	public Connection getConnection() throws SQLException {

		try {
			Class.forName("com.mysql.cj.jdbc.Driver");

		} catch (ClassNotFoundException e) {
			throw new IllegalStateException(
					"JDBCドライバを読み込めませんでした", e);
		}

		return DriverManager.getConnection(
				JDBC_URL, DB_USER, DB_PASS);
	}

	// Applicantテーブルに追加
	// INSERT実行後に自動採番されたIDを返す
	public int insertApplicant(
			Connection conn, ApplicationForm form)
			throws SQLException {

		String sql = "INSERT INTO applicants ("
				+ "name_sei, "
				+ "name_mei, "
				+ "name_sei_kana, "
				+ "name_mei_kana, "
				+ "phone, "
				+ "email"
				+ ") VALUES (?, ?, ?, ?, ?, ?)";

		// 自動採番された主キーを取得するための指定
		try (PreparedStatement pStmt = conn.prepareStatement(
				sql, Statement.RETURN_GENERATED_KEYS)) {

			pStmt.setString(1, form.getName_sei());
			pStmt.setString(2, form.getName_mei());
			pStmt.setString(3, form.getName_sei_kana());
			pStmt.setString(4, form.getName_mei_kana());
			pStmt.setString(5, form.getPhone());
			pStmt.setString(6, form.getEmail());

			// INSERT実行
			pStmt.executeUpdate();

			// 自動採番されたIDを取得
			try (ResultSet rs = pStmt.getGeneratedKeys()) {

				if (rs.next()) {
					return rs.getInt(1);
				}
			}
		}

		throw new SQLException(
				"申込者IDを取得できませんでした");
	}

	// Applicationテーブルに追加
	public int insertApplication(
			Connection conn,
			ApplicationForm form,
			int applicantId) throws SQLException {

		String sql = "INSERT INTO applications ("
				+ "applicant_id, "
				+ "name_sei, "
				+ "name_mei, "
				+ "name_sei_kana, "
				+ "name_mei_kana, "
				+ "phone, "
				+ "email, "
				+ "request_type, "
				+ "message"
				+ ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

		try (PreparedStatement pStmt = conn.prepareStatement(sql)) {

			pStmt.setInt(1, applicantId);
			pStmt.setString(2, form.getName_sei());
			pStmt.setString(3, form.getName_mei());
			pStmt.setString(4, form.getName_sei_kana());
			pStmt.setString(5, form.getName_mei_kana());
			pStmt.setString(6, form.getPhone());
			pStmt.setString(7, form.getEmail());
			pStmt.setString(8, form.getRequest_type());
			pStmt.setString(9, form.getMessage());

			// INSERT実行
			return pStmt.executeUpdate();
		}
	}

	// 申込情報一覧のデータSELECT（検索条件付き）
	public List<ApplicationListDto> selectApplicationList(
	        Connection conn,
	        String name,
	        String requestType,
	        String status) throws SQLException {

	    StringBuilder sql = new StringBuilder();

	    sql.append("SELECT `applications`.`application_id` AS 申込ID, ");
	    sql.append("`applications`.`received_at` AS 受付日, ");
	    sql.append("CONCAT(`applications`.`name_sei`, ' ', `applications`.`name_mei`) AS 氏名, ");
	    sql.append("`applications`.`phone` AS 電話番号, ");
	    sql.append("`applications`.`request_type` AS 申込種別, ");
	    sql.append("`applications`.`status` AS ステータス ");
	    sql.append("FROM `applications` ");
	    sql.append("WHERE 1=1 ");

	    // 氏名が入力されている場合
	    if (name != null && !name.isBlank()) {
	        sql.append("AND (CONCAT(`applications`.`name_sei`, `applications`.`name_mei`) LIKE ? ");
	        sql.append("OR CONCAT(`applications`.`name_sei`, ' ', `applications`.`name_mei`) LIKE ?) ");
	    }

	    // 申込種別が選択されている場合
	    if (requestType != null && !requestType.isBlank()) {
	        sql.append("AND `applications`.`request_type` = ? ");
	    }

	    // ステータスが選択されている場合
	    if (status != null && !status.isBlank()) {
	        sql.append("AND `applications`.`status` = ? ");
	    }

	    sql.append("ORDER BY `applications`.`received_at` DESC");

	    try (PreparedStatement pStmt = conn.prepareStatement(sql.toString())) {

	        int index = 1;

	        // 検索条件をセット
	        if (name != null && !name.isBlank()) {
	            String keyword = "%" + name.replace(" ", "").replace("　", "") + "%";
	            pStmt.setString(index++, keyword);
	            pStmt.setString(index++, "%" + name + "%");
	        }

	        if (requestType != null && !requestType.isBlank()) {
	            pStmt.setString(index++, requestType);
	        }

	        if (status != null && !status.isBlank()) {
	            pStmt.setString(index++, status);
	        }

	        try (ResultSet rs = pStmt.executeQuery()) {

	            List<ApplicationListDto> list = new ArrayList<>();

	            while (rs.next()) {
	                ApplicationListDto dto = new ApplicationListDto();

	                dto.setApplicationId(rs.getInt("申込ID"));
	                dto.setReceivedAt(rs.getTimestamp("受付日").toLocalDateTime());
	                dto.setName(rs.getString("氏名"));
	                dto.setPhone(rs.getString("電話番号"));
	                dto.setRequestType(rs.getString("申込種別"));
	                dto.setStatus(rs.getString("ステータス"));

	                list.add(dto);
	            }

	            return list;
	        }
	    }
	}

	//申請者詳細画面のデータSELECT
	public ApplicationDetailDto selectApplicationDetail(Connection conn, Integer id)
			throws SQLException {

		String sql = "SELECT `applications`.`application_id` AS 申込ID,\n"
				+ "`applicants`.`applicant_id` AS 申込者ID,\n"
				+ "`applicants`.`name_sei` AS 姓,\n"
				+ "`applicants`.`name_mei` AS 名,\n"
				+ "`applicants`.`name_sei_kana` AS 姓フリガナ,\n"
				+ "`applicants`.`name_mei_kana` AS 名フリガナ,\n"
				+ "CONCAT(`applications`.`name_sei`,\" \", `applications`.`name_mei`) AS 氏名,\n"
				+ "CONCAT(`applications`.`name_sei_kana`,\" \",`applications`.`name_mei_kana`) AS フリガナ,\n"
				+ "`applications`.`phone` AS 電話番号,\n"
				+ "`applications`.`email` AS メールアドレス,\n"
				+ "`applicants`.`address` AS 住所,\n"
				+ "`applications`.`request_type` AS 申込種別,\n"
				+ "`applications`.`message` AS 問い合わせ内容,\n"
				+ "`applications`.`received_at` AS 受付日,\n"
				+ "`applications`.`visit_datetime` AS 来所予定日,\n"
				+ "`applications`.`status` AS ステータス,\n"
				+ "`applicants`.`birth_date` AS 誕生年月日,\n"
				+ "`applicants`.`disability_details` AS 障がい内容,\n"
				+ "`applicants`.`has_disability_certificate` AS 障がい者手帳の有無\n"
				+ "FROM `applications`\n"
				+ "JOIN `applicants`\n"
				+ "ON `applications`.`applicant_id` = `applicants`.`applicant_id`\n"
				+ "WHERE `applications`.`application_id` = ?";

		try (PreparedStatement pStmt = conn.prepareStatement(sql)) {

			pStmt.setInt(1, id);

			try (ResultSet rs = pStmt.executeQuery()) {

				if (rs.next()) {
					ApplicationDetailDto dto = new ApplicationDetailDto();

					dto.setApplicationId(rs.getInt("申込ID"));
					dto.setApplicantId(rs.getInt("申込者ID"));

					dto.setNameSei(rs.getString("姓"));
					dto.setNameMei(rs.getString("名"));
					dto.setNameSeiKana(rs.getString("姓フリガナ"));
					dto.setNameMeiKana(rs.getString("名フリガナ"));

					dto.setName(rs.getString("氏名"));
					dto.setNameKana(rs.getString("フリガナ"));
					dto.setPhone(rs.getString("電話番号"));
					dto.setEmail(rs.getString("メールアドレス"));
					dto.setAddress(rs.getString("住所"));

					dto.setRequestType(rs.getString("申込種別"));
					dto.setMessage(rs.getString("問い合わせ内容"));
					dto.setReceivedAt(rs.getTimestamp("受付日").toLocalDateTime());
					dto.setVisitDateTime(
							rs.getTimestamp("来所予定日") != null ? rs.getTimestamp("来所予定日").toLocalDateTime() : null);
					dto.setStatus(rs.getString("ステータス"));
					dto.setBirthDate(
							rs.getDate("誕生年月日") != null ? rs.getDate("誕生年月日").toLocalDate() : null);
					dto.setDisabilityDetails(rs.getString("障がい内容"));

					boolean certificate = rs.getBoolean("障がい者手帳の有無");
					//wasNullで直前のrs(getBoolean)を確認する
					if (rs.wasNull()) {
						dto.setHasDisabilityCertificate(null);
					} else {
						dto.setHasDisabilityCertificate(certificate);
					}

					return dto;
				}
				return null;
			}
		}

	}

	//Applicantsテーブルの更新
	public void updateApplicant(Connection conn, ApplicationEditForm form)
			throws SQLException {

		String sql = "UPDATE `applicants` SET "
				+ "`name_sei` = ?, "
				+ "`name_mei` = ?, "
				+ "`name_sei_kana` = ?, "
				+ "`name_mei_kana` = ?, "
				+ "`phone` = ?, "
				+ "`email` = ?, "
				+ "`address` = ?, "
				+ "`birth_date` = ?, "
				+ "`disability_details` = ?, "
				+ "`has_disability_certificate` = ? "
				+ "WHERE `applicant_id` = ?";

		try (PreparedStatement pStmt = conn.prepareStatement(sql)) {

			pStmt.setString(1, form.getNameSei());
			pStmt.setString(2, form.getNameMei());
			pStmt.setString(3, form.getNameSeiKana());
			pStmt.setString(4, form.getNameMeiKana());
			pStmt.setString(5, form.getPhone());
			pStmt.setString(6, form.getEmail());
			pStmt.setString(7, form.getAddress());
			//PreparedStatement の setDate() は java.sql.Date を受け取るため変換必要
			pStmt.setDate(8, form.getBirthDate() == null
					? null
					: java.sql.Date.valueOf(form.getBirthDate()));
			pStmt.setString(9, form.getDisabilityDetails());
			pStmt.setObject(10, form.getHasDisabilityCertificate() == null
			        ? null
			        : form.getHasDisabilityCertificate());
			pStmt.setInt(11, form.getApplicantId());
			
			pStmt.executeUpdate();

		}

	}
	
	
	//Applicationテーブルの更新
	public void updateApplication(Connection conn, ApplicationEditForm form)
			throws SQLException{
		
		String sql = "UPDATE `applications`\n"
				+ "SET\n"
				+ "`name_sei`= ?,\n"
				+ "`name_mei`= ?,\n"
				+ "`name_sei_kana`= ?,\n"
				+ "`name_mei_kana`= ?,\n"
				+ "`phone`= ?,\n"
				+ "`email`= ?,\n"
				+ "`request_type`= ?,\n"
				+ "`message`= ?,\n"
				+ "`visit_datetime`= ?,\n"
				+ "`status`= ?\n"
				+ "WHERE `application_id` = ?";
		
		try(PreparedStatement pStmt = conn.prepareStatement(sql)){
			
			pStmt.setString(1, form.getNameSei());
			pStmt.setString(2, form.getNameMei());
			pStmt.setString(3, form.getNameSeiKana());
			pStmt.setString(4, form.getNameMeiKana());
			pStmt.setString(5, form.getPhone());
			pStmt.setString(6, form.getEmail());
			pStmt.setString(7, form.getRequestType());
			pStmt.setString(8, form.getMessage());
			pStmt.setTimestamp(9, form.getVisitDatetime() == null
			           ? null
			           : java.sql.Timestamp.valueOf(form.getVisitDatetime()));
			pStmt.setString(10, form.getStatus());
			pStmt.setInt(11, form.getApplicationId());
			
			pStmt.executeUpdate();
			
		}
		
	}
	
	
	// Applicationテーブルの削除
	public void deleteApplication(Connection conn, Integer applicationId)
	        throws SQLException {

	    String sql = "DELETE FROM `applications` "
	            + "WHERE `application_id` = ?";

	    try (PreparedStatement pStmt = conn.prepareStatement(sql)) {

	        pStmt.setInt(1, applicationId);

	        pStmt.executeUpdate();
	    }
	}

}