package com.example.service;

import cn.hutool.core.date.DateUtil;
import com.example.entity.ScoreRecord;
import com.example.mapper.ScoreRecordMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ScoreRecordService {
    @Resource
    private ScoreRecordMapper scoreRecordMapper;

    public void add(ScoreRecord scoreRecord) {
        scoreRecord.setCreateTime(DateUtil.now());
        scoreRecordMapper.insert(scoreRecord);
    }

    public PageInfo<ScoreRecord> selectPage(ScoreRecord scoreRecord, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<ScoreRecord> list = scoreRecordMapper.selectAll(scoreRecord);
        return PageInfo.of(list);
    }
}