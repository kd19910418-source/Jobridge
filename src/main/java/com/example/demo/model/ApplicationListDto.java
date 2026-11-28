package com.example.demo.model;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class ApplicationListDto {
	public LocalDateTime receivedAt;
	public String name;
	public String phone;
	public String requestType;
	public String status;
}
