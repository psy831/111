package com.example.controller;

import com.example.common.Result;
import com.example.entity.InheritorApply;
import com.example.service.InheritorApplyService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 传承人入驻申请控制层 (Controller)
 */
@RestController
@RequestMapping("/inheritorApply")
public class InheritorApplyController {

    @Resource
    private InheritorApplyService inheritorApplyService;

    /**
     * 新增申请 (前台普通用户调用)
     */
    @PostMapping("/add")
    public Result add(@RequestBody InheritorApply inheritorApply) {
        inheritorApplyService.add(inheritorApply);
        return Result.success();
    }

    /**
     * 删除申请记录 (管理端调用)
     */
    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        inheritorApplyService.deleteById(id);
        return Result.success();
    }

    /**
     * 审核通过 (管理端调用)
     */
    @PutMapping("/approve")
    public Result approve(@RequestBody InheritorApply inheritorApply) {
        inheritorApplyService.approve(inheritorApply);
        return Result.success();
    }

    /**
     * 审核驳回 (管理端调用)
     */
    @PutMapping("/reject")
    public Result reject(@RequestBody InheritorApply inheritorApply) {
        inheritorApplyService.reject(inheritorApply);
        return Result.success();
    }

    /**
     * 分页查询申请列表 (管理端调用)
     */
    @GetMapping("/selectPage")
    public Result selectPage(InheritorApply inheritorApply,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<InheritorApply> page = inheritorApplyService.selectPage(inheritorApply, pageNum, pageSize);
        return Result.success(page);
    }

    /**
     * 查询所有申请记录 (前台普通用户查询自己记录时调用)
     */
    @GetMapping("/selectAll")
    public Result selectAll(InheritorApply inheritorApply) {
        List<InheritorApply> list = inheritorApplyService.selectAll(inheritorApply);
        return Result.success(list);
    }
}