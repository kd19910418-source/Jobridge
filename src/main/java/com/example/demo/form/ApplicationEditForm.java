package com.example.demo.form;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import lombok.Data;

@Data
public class ApplicationEditForm {

	//申込者情報の編集
	private Integer applicantId;
	
	@NotBlank
	private String nameSei;

	@NotBlank
	private String nameMei;

	@NotBlank
	private String nameSeiKana;

	@NotBlank
	private String nameMeiKana;

	@NotBlank
	private String phone;

	@NotBlank
	@Email
	private String email;

	private String address;
	private LocalDate birthDate;
	private String disabilityDetails;
	private Boolean hasDisabilityCertificate;

	//申込情報の修正
	private Integer applicationId;

	@NotBlank
	private String requestType;

	@NotBlank
	private String message;

	private LocalDateTime visitDatetime;

	@NotBlank
	private String status;

}
