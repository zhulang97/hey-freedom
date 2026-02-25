package com.heyfreedom.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.heyfreedom.entity.FundRecord;
import com.heyfreedom.mapper.FundRecordMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class FundService {
    
    private final FundRecordMapper fundRecordMapper;
    
    public Map<String, Object> getFundStats(Long userId) {
        LambdaQueryWrapper<FundRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FundRecord::getUserId, userId);
        
        List<FundRecord> records = fundRecordMapper.selectList(wrapper);
        
        BigDecimal totalSaved = records.stream()
            .map(FundRecord::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalSaved", totalSaved);
        stats.put("recordCount", records.size());
        
        if (!records.isEmpty()) {
            stats.put("averageMonthly", totalSaved);
        } else {
            stats.put("averageMonthly", BigDecimal.ZERO);
        }
        
        return stats;
    }
    
    public List<FundRecord> getRecords(Long userId, int page, int size) {
        LambdaQueryWrapper<FundRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FundRecord::getUserId, userId)
               .orderByDesc(FundRecord::getCreatedAt);
        
        return fundRecordMapper.selectList(wrapper);
    }
    
    public FundRecord addRecord(Long userId, BigDecimal amount, String note) {
        FundRecord record = new FundRecord();
        record.setUserId(userId);
        record.setAmount(amount);
        record.setNote(note);
        
        fundRecordMapper.insert(record);
        return record;
    }
}
