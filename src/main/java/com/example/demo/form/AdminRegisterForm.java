package com.example.demo.form;

import lombok.Data;

@Data
public class AdminRegisterForm {

	private String loginId;
	private String password;
	private String confirmPassword;
	private String displayName;
	
}
