package com.example.controller;

import com.example.common.Result;
import com.example.entity.InheritorComment;
import com.example.service.InheritorCommentService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/inheritorComment")
public class InheritorCommentController {

    @Resource
    private InheritorCommentService inheritorCommentService;

    // 用户发表留言
    @PostMapping("/add")
    public Result add(@RequestBody InheritorComment inheritorComment) {
        inheritorCommentService.add(inheritorComment);
        return Result.success();
    }

    // 大师进行回复
    @PutMapping("/update")
    public Result update(@RequestBody InheritorComment inheritorComment) {
        inheritorCommentService.updateById(inheritorComment);
        return Result.success();
    }

    // 删除留言
    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id) {
        inheritorCommentService.deleteById(id);
        return Result.success();
    }

    // 查询该大师下的所有问答
    @GetMapping("/selectAll")
    public Result selectAll(InheritorComment inheritorComment) {
        List<InheritorComment> list = inheritorCommentService.selectAll(inheritorComment);
        return Result.success(list);
    }
}