package com.example.demo.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import lombok.Data;

@Data
public class AdminRegisterForm {

	@NotBlank(message = "ログインIDを入力してください")
	private String loginId;
	
	@NotBlank(message = "パスワードを入力してください")
	@Size(min = 4, max = 64, message = "パスワードは4文字以上64文字以内で入力してください")
	private String password;
	
	@NotBlank(message = "確認用パスワードを入力してください")
	private String confirmPassword;
	
	@NotBlank(message = "表示名を入力してください")
	private String displayName;
	
}
