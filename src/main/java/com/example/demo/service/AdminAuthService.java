package com.example.demo.service;

import java.sql.SQLException;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.demo.dao.AdminUserDao;
import com.example.demo.form.AdminRegisterForm;
import com.example.demo.model.AdminUserDto;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class AdminAuthService {

	private final AdminUserDao dao;

	//	Spring Security Cryptoというライブラリにあらかじめ用意されている、BCryptPasswordEncoderクラスを使う
	private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

	//	ログインIDが存在するか探す
	public AdminUserDto findByLoginId(String loginId) {

		try {
			AdminUserDto dto = dao.findByLoginId(loginId);

			return dto;

		} catch (SQLException e) {

			throw new IllegalStateException("管理者情報の検索に失敗しました", e);
		}
	}

	//	パスワード認証処理
	public AdminUserDto adminAuth(String loginId, String password) {

		//ログインIDが存在するか探すメソッド呼び出し
		AdminUserDto dto = this.findByLoginId(loginId);

		//ログインIDが存在しない場合の処理
		if (dto == null) {
			return null;
		}

		//一致するログインIDに対するパスワードの照合
		//matches() 入力されたパスワードと保存済みのハッシュ値を照合する
		if (passwordEncoder.matches(password, dto.getPassword())) {
			return dto;
		}

		//パスワードが一致しない場合はnullを返す
		return null;
	}

	//パスワードをハッシュ化する処理
	public String encodePassword(String password) {

		return passwordEncoder.encode(password);

	}

	//管理者情報の登録
	public void registerAdmin(AdminRegisterForm form) {
		
		//ログインIDの重複チェック
		AdminUserDto existingUser = findByLoginId(form.getLoginId());
		if(existingUser != null) {
			throw new IllegalArgumentException("このログインIDは既に使用されています");
		}

		//入力されたパスワードをハッシュ化
		String hashedPassword = passwordEncoder.encode(form.getPassword());

		
		//入力された情報をAdminUserDtoにセット
		AdminUserDto dto = new AdminUserDto();
		dto.setLoginId(form.getLoginId());
		dto.setPassword(hashedPassword);
		dto.setDisplayName(form.getDisplayName());
		
		try {
			dao.insertAdminUser(dto);

		} catch (SQLException e) {
			throw new IllegalStateException("登録に失敗しました", e);
		}

	}
}
