package com.example.controller;

import com.example.common.Result;
import com.example.entity.ScoreRecord;
import com.example.service.ScoreRecordService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/scoreRecord")
public class ScoreRecordController {

    @Resource
    private ScoreRecordService scoreRecordService;

    @GetMapping("/selectPage")
    public Result selectPage(ScoreRecord scoreRecord,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<ScoreRecord> page = scoreRecordService.selectPage(scoreRecord, pageNum, pageSize);
        return Result.success(page);
    }
}