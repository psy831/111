package com.example.controller;

import com.example.common.Result;
import com.example.entity.Inheritor;
import com.example.service.InheritorService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 活态传承人控制层 (Controller)
 */
@RestController
@RequestMapping("/inheritor")
public class InheritorController {

    @Resource
    private InheritorService inheritorService;

    /**
     * 新增
     */
    @PostMapping("/add")
    public Result add(@RequestBody Inheritor inheritor) {
        inheritorService.add(inheritor);
        return Result.success();
    }

    /**
     * 根据ID删除
     */
    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        inheritorService.deleteById(id);
        return Result.success();
    }

    /**
     * 更新
     */
    @PutMapping("/update")
    public Result updateById(@RequestBody Inheritor inheritor) {
        inheritorService.updateById(inheritor);
        return Result.success();
    }

    /**
     * 根据ID查询
     */
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        Inheritor inheritor = inheritorService.selectById(id);
        return Result.success(inheritor);
    }

    /**
     * 查询所有
     */
    @GetMapping("/selectAll")
    public Result selectAll(Inheritor inheritor) {
        List<Inheritor> list = inheritorService.selectAll(inheritor);
        return Result.success(list);
    }

    /**
     * 分页查询
     */
    @GetMapping("/selectPage")
    public Result selectPage(Inheritor inheritor,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<Inheritor> page = inheritorService.selectPage(inheritor, pageNum, pageSize);
        return Result.success(page);
    }
}