package com.example.mapper;

import com.example.entity.Goods;
import java.util.List;

public interface GoodsMapper {
    void insert(Goods goods);
    void updateById(Goods goods);
    void deleteById(Integer id);
    Goods selectById(Integer id);
    List<Goods> selectAll(Goods goods);
}