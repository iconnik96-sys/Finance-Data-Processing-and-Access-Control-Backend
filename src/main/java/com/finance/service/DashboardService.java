package com.finance.service;

import com.finance.enums.RecordType;
import com.finance.repository.FinancialRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final FinancialRecordRepository recordRepository;

    public Map<String, Object> getSummary() {
        BigDecimal totalIncome  = recordRepository.sumByType(RecordType.INCOME);
        BigDecimal totalExpense = recordRepository.sumByType(RecordType.EXPENSE);
        BigDecimal netBalance   = totalIncome.subtract(totalExpense);

        Map<String, Object> summary = new HashMap<>();
        summary.put("totalIncome", totalIncome);
        summary.put("totalExpense", totalExpense);
        summary.put("netBalance", netBalance);
        summary.put("totalRecords", recordRepository.countByDeletedFalse());
        return summary;
    }

    public List<Map<String, Object>> getMonthlyTrends(int months) {
        LocalDate startDate = LocalDate.now().minusMonths(months).withDayOfMonth(1);
        List<Object[]> rows = recordRepository.monthlyTrends(startDate);

        // Group income and expense by year-month
        Map<String, Map<String, Object>> grouped = new java.util.LinkedHashMap<>();

        for (Object[] row : rows) {
            int yr          = ((Number) row[0]).intValue();
            int mo          = ((Number) row[1]).intValue();
            String type     = (String) row[2];
            BigDecimal amt  = (BigDecimal) row[3];
            String key      = yr + "-" + String.format("%02d", mo);

            grouped.computeIfAbsent(key, k -> {
                Map<String, Object> m = new HashMap<>();
                m.put("month", key);
                m.put("income",  BigDecimal.ZERO);
                m.put("expense", BigDecimal.ZERO);
                return m;
            });

            if (type.equals("INCOME"))  grouped.get(key).put("income", amt);
            else                        grouped.get(key).put("expense", amt);
        }

        return new java.util.ArrayList<>(grouped.values());
    }

    public List<Map<String, Object>> getCategoryTotals() {
        return recordRepository.categoryTotals().stream().map(row -> {
            Map<String, Object> m = new HashMap<>();
            m.put("category", row[0]);
            m.put("type",     row[1]);
            m.put("total",    row[2]);
            return m;
        }).toList();
    }

    public List<Object> getRecentActivity() {
        return recordRepository.findRecentRecords(
                org.springframework.data.domain.PageRequest.of(0, 10)
        ).stream().map(r -> (Object) r).toList();
    }
}
