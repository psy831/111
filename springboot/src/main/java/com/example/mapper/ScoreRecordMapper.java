package com.example.mapper;

import com.example.entity.ScoreRecord;
import java.util.List;

public interface ScoreRecordMapper {
    void insert(ScoreRecord scoreRecord);
    List<ScoreRecord> selectAll(ScoreRecord scoreRecord);
}