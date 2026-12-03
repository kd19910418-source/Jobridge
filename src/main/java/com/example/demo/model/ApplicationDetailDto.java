package com.example.demo.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.Data;

@Data
public class ApplicationDetailDto {

	//申込内容から
	private Integer applicationId;
	private Integer applicantId;
	private String name;
	private String nameKana;
	
	private String phone;
	private String email;
    private String address;

	
	private String requestType;
	private String message;
	private LocalDateTime receivedAt;
	private LocalDateTime visitDateTime;
	private String status;
	
	
	//登録情報から
//	private Integer applicantId;
    private String nameSei;
    private String nameMei;
    private String nameSeiKana;
    private String nameMeiKana;
//    private String phone;
//    private String email;

    private LocalDate birthDate;
    private String disabilityDetails;
    private Boolean hasDisabilityCertificate;
}
