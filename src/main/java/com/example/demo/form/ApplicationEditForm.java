package com.example.demo.form;

import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.Data;

@Data
public class ApplicationEditForm {

	//申込者情報の編集
	private Integer applicantId;
    private String nameSei;
    private String nameMei;
    private String nameSeiKana;
    private String nameMeiKana;
    private String phone;
    private String email;
    private String address;


    private LocalDate birthDate;
    private String disabilityDetails;
    private Boolean hasDisabilityCertificate;
    
    
    //申込情報の修正
    private Integer applicationId;
   	private String requestType;
	private String message;
	private LocalDateTime visitDatetime;
	private String status;

	
}
