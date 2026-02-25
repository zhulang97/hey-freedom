package com.heyfreedom.controller;

import com.heyfreedom.entity.FundRecord;
import com.heyfreedom.service.FundService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/fund")
@RequiredArgsConstructor
public class FundController {
    
    private final FundService fundService;
    
    @GetMapping("/stats")
    public Map<String, Object> getStats(@RequestParam Long userId) {
        return fundService.getFundStats(userId);
    }
    
    @GetMapping("/records")
    public List<FundRecord> getRecords(
            @RequestParam Long userId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return fundService.getRecords(userId, page, size);
    }
    
    @PostMapping("/record")
    public Map<String, Object> addRecord(
            @RequestParam Long userId,
            @RequestParam BigDecimal amount,
            @RequestParam(required = false) String note) {
        FundRecord record = fundService.addRecord(userId, amount, note);
        
        Map<String, Object> result = new HashMap<>();
        result.put("id", record.getId());
        result.put("amount", record.getAmount());
        result.put("note", record.getNote());
        
        return result;
    }
}
