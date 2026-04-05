package com.example.mapper;

import com.example.entity.InheritorApply;
import java.util.List;

/**
 * 传承人入驻申请数据访问层接口
 */
public interface InheritorApplyMapper {

    void insert(InheritorApply inheritorApply);

    void updateById(InheritorApply inheritorApply);

    List<InheritorApply> selectAll(InheritorApply inheritorApply);

    void deleteById(Integer id);
}