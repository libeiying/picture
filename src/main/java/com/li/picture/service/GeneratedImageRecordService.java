package com.li.picture.service;

import com.li.picture.entity.GeneratedImageRecordEntity;
import com.li.picture.mapper.GeneratedImageRecordMapper;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GeneratedImageRecordService {

    private final GeneratedImageRecordMapper generatedImageRecordMapper;

    public GeneratedImageRecordService(GeneratedImageRecordMapper generatedImageRecordMapper) {
        this.generatedImageRecordMapper = generatedImageRecordMapper;
    }

    @Transactional(rollbackFor = Exception.class)
    public int saveBatch(List<GeneratedImageRecordEntity> entities) {
        int count = 0;
        for (GeneratedImageRecordEntity entity : entities) {
            count += generatedImageRecordMapper.insert(entity);
        }
        return count;
    }
}
