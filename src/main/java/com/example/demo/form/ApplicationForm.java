package com.example.demo.form;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import lombok.Data;

@Data
public class ApplicationForm {

	//バリデーション(入力チェック)をアノテーションで行う
	//空白を許可せず、emailがメールアドレス形式であることをチェックするように設定
	@NotBlank
	private String name_sei;
	@NotBlank
	private String name_mei;
	@NotBlank
	private String name_sei_kana;
	@NotBlank
	private String name_mei_kana;
	@NotBlank
	private String phone;
	@NotBlank
	@Email
	private String email;
	@NotBlank
	private String request_type;
	@NotBlank
	private String message;
}