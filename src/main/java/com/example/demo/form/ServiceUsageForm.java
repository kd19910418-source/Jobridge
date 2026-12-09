package com.example.demo.form;

import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;

import lombok.Data;

@Data
public class ServiceUsageForm {

	private Integer usageId;
    private Integer applicantId;
    private Integer applicationId;
    
    @NotNull(message = "利用開始日を入力してください")
    private LocalDate usageStartDate;
    
    private LocalDate usageEndDate;
}