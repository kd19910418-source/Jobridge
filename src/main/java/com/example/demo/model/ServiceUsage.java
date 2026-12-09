package com.example.demo.model;

import java.time.LocalDate;

import lombok.Data;

@Data
public class ServiceUsage {

	private Integer usageId;
    private Integer applicantId;
    private LocalDate usageStartDate;
    private LocalDate usageEndDate;
    
}
