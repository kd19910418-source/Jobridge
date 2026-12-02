package com.example.demo.model;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class ApplicationListDto {
	private Integer applicationId;
	private LocalDateTime receivedAt;
	private String name;
	private String phone;
	private String requestType;
	private String status;
} 
