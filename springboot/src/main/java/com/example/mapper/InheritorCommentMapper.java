package com.example.mapper;

import com.example.entity.InheritorComment;
import java.util.List;

public interface InheritorCommentMapper {
    void insert(InheritorComment inheritorComment);
    void updateById(InheritorComment inheritorComment);
    void deleteById(Integer id);
    List<InheritorComment> selectAll(InheritorComment inheritorComment);
}