package com.example.service;

import cn.hutool.core.date.DateUtil;
import com.example.entity.InheritorComment;
import com.example.mapper.InheritorCommentMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InheritorCommentService {

    @Resource
    private InheritorCommentMapper inheritorCommentMapper;

    // 用户新增留言
    public void add(InheritorComment inheritorComment) {
        inheritorComment.setCreateTime(DateUtil.now()); // 自动获取当前系统时间
        inheritorCommentMapper.insert(inheritorComment);
    }

    // 大师回复留言
    public void updateById(InheritorComment inheritorComment) {
        // 如果传入了回复内容，则自动打上回复时间的时间戳
        if (inheritorComment.getReplyContent() != null && !inheritorComment.getReplyContent().trim().isEmpty()) {
            inheritorComment.setReplyTime(DateUtil.now());
        }
        inheritorCommentMapper.updateById(inheritorComment);
    }

    public void deleteById(Integer id) {
        inheritorCommentMapper.deleteById(id);
    }

    public List<InheritorComment> selectAll(InheritorComment inheritorComment) {
        return inheritorCommentMapper.selectAll(inheritorComment);
    }
}