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

	//申込情報一覧のデータSELECT
	public List<ApplicationListDto> selectApplicationList(Connection conn)
			throws SQLException {

		String sql = "SELECT `applications`.`application_id` AS 申込ID,\r\n"
				+ "`applications`.`received_at` AS 受付日,\r\n"
				+ "CONCAT(`applications`.`name_sei`,\" \",`applications`.`name_mei`) AS 氏名,\r\n"
				+ "`applications`.`phone` AS 電話番号,\r\n"
				+ "`applications`.`request_type` AS 申込種別,\r\n"
				+ "`applications`.`status` AS ステータス\r\n"
				+ "FROM `applications`\r\n"
				+ "ORDER BY `applications`.`received_at` DESC";

		try (PreparedStatement pStmt = conn.prepareStatement(sql)) {

			//selectを実行
			try (ResultSet rs = pStmt.executeQuery()) {

				//結果を入れるListの準備
				List<ApplicationListDto> list = new ArrayList<>();

				//結果の取り出し(dtoインスタンスを作り、listに格納していく)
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
			throws SQLException{
		
		String sql = "SELECT `applications`.`application_id` AS 申込ID,\n"
				+ "`applicants`.`applicant_id` AS 申込者ID,\n"
				+ "CONCAT(`applications`.`name_sei`,\" \", `applications`.`name_mei`) AS 氏名,\n"
				+ "CONCAT(`applications`.`name_sei_kana`,\" \",`applications`.`name_mei_kana`) AS フリガナ,\n"
				+ "`applications`.`phone` AS 電話番号,\n"
				+ "`applications`.`email` AS メールアドレス,\n"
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
		
		try(PreparedStatement pStmt = conn.prepareStatement(sql)){
			
			pStmt.setInt(1, id);
			
			try(ResultSet rs = pStmt.executeQuery()){
				
				if(rs.next()) {
					ApplicationDetailDto dto = new ApplicationDetailDto();
					
					dto.setApplicationId(rs.getInt("申込ID"));
					dto.setApplicantId(rs.getInt("申込者ID"));
					dto.setName(rs.getString("氏名"));
					dto.setNameKana(rs.getString("フリガナ"));
					dto.setPhone(rs.getString("電話番号"));
					dto.setEmail(rs.getString("メールアドレス"));
					dto.setRequestType(rs.getString("申込種別"));
					dto.setMessage(rs.getString("問い合わせ内容"));
					dto.setReceivedAt(rs.getTimestamp("受付日").toLocalDateTime());
					dto.setVisitDateTime(
							rs.getTimestamp("来所予定日") != null ? rs.getTimestamp("来所予定日").toLocalDateTime() : null
							);
					dto.setStatus(rs.getString("ステータス"));
					dto.setBirthDate(
							rs.getDate("誕生年月日") != null ? rs.getDate("誕生年月日").toLocalDate() : null
							);
					dto.setDisabilityDetails(rs.getString("障がい内容"));
					
					boolean certificate = rs.getBoolean("障がい者手帳の有無");
					//wasNullで直前のrs(getBoolean)を確認する
					if(rs.wasNull()) {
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

}