package com.example.demo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.stereotype.Repository;

import com.example.demo.model.AdminUserDto;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Repository
public class AdminUserDao {

	private final ApplicationDao dao;

	//一致するログインIDを検索し、その情報を取得
	public AdminUserDto findByLoginId(String loginId)
			throws SQLException {

		try (Connection conn = dao.getConnection()) {

			String sql = "SELECT `admin_id` AS 管理者ID,\n"
					+ "`login_id` AS ログインID,\n"
					+ "`password` AS パスワード,\n"
					+ "`display_name` AS 表示名\n"
					+ "FROM `admin_users` \n"
					+ "WHERE `login_id` = ?";

			try (PreparedStatement pStmt = conn.prepareStatement(sql)) {

				pStmt.setString(1, loginId);

				try (ResultSet rs = pStmt.executeQuery()) {

					AdminUserDto dto = new AdminUserDto();

					if (rs.next()) {
						dto.setAdminId(rs.getInt("管理者ID"));
						dto.setLoginId(rs.getString("ログインID"));
						dto.setPassword(rs.getString("パスワード"));
						dto.setDisplayName(rs.getString("表示名"));

						return dto;
					}

					return null;
				}
			}
		}
	}

	//管理者の登録情報をテーブルに追加(パスワードはServiceでハッシュ化済)
	public void insertAdminUser(AdminUserDto dto)
			throws SQLException {

		try (Connection conn = dao.getConnection()) {

			String sql = "INSERT INTO \n"
					+ "`admin_users`\n"
					+ "(\n"
					+ "    `login_id`,\n"
					+ "    `password`,\n"
					+ "    `display_name`\n"
					+ ")\n"
					+ "VALUES (?,?,?)";
			
			try(PreparedStatement pStmt = conn.prepareStatement(sql)){
				
				pStmt.setString(1, dto.getLoginId());
				pStmt.setString(2, dto.getPassword());
				pStmt.setString(3, dto.getDisplayName());
				
				pStmt.executeUpdate();
			}

		}
	}

}
