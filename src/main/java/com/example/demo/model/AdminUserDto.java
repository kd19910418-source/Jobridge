package com.example.demo.model;

import lombok.Data;

@Data
public class AdminUserDto {
	
	private Integer adminId;
	private String loginId;
	private String password;
	private String displayName;

}
