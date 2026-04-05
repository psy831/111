package com.example.service;

import com.example.entity.Inheritor;
import com.example.mapper.InheritorMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 活态传承人业务逻辑层 (Service)
 */
@Service
public class InheritorService {

    @Resource
    private InheritorMapper inheritorMapper;

    /**
     * 新增
     */
    public void add(Inheritor inheritor) {
        inheritorMapper.insert(inheritor);
    }

    /**
     * 根据ID删除
     */
    public void deleteById(Integer id) {
        inheritorMapper.deleteById(id);
    }

    /**
     * 更新
     */
    public void updateById(Inheritor inheritor) {
        inheritorMapper.updateById(inheritor);
    }

    /**
     * 根据ID查询
     */
    public Inheritor selectById(Integer id) {
        return inheritorMapper.selectById(id);
    }

    /**
     * 查询所有
     */
    public List<Inheritor> selectAll(Inheritor inheritor) {
        return inheritorMapper.selectAll(inheritor);
    }

    /**
     * 分页查询
     */
    public PageInfo<Inheritor> selectPage(Inheritor inheritor, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Inheritor> list = inheritorMapper.selectAll(inheritor);
        return PageInfo.of(list);
    }
}