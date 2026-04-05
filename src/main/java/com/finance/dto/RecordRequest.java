package com.finance.dto;

import com.finance.enums.RecordType;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class RecordRequest {
    private BigDecimal amount;
    private RecordType type;  // INCOME or EXPENSE
    private String category;
    private LocalDate date;
    private String notes;
}
