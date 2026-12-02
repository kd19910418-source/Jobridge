package com.example.demo.model;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class ApplicationDto {

	private Integer applicationId;
	private Integer applicantId;
	private String nameSei;
	private String nameMei;
	private String nameSeiKana;
	private String nameMeiKana;
	
	private String phone;
	private String email;
	
	private String requestType;
	private String message;
	private LocalDateTime receivedAt;
	private LocalDateTime visitDatetime;
	private String status;
	
	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;
	
}
