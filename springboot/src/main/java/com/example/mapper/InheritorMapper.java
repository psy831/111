package com.example.mapper;

import com.example.entity.Inheritor;
import java.util.List;

/**
 * 活态传承人数据访问层接口 (Mapper)
 */
public interface InheritorMapper {

    /**
     * 新增传承人
     */
    void insert(Inheritor inheritor);

    /**
     * 根据ID删除传承人
     */
    void deleteById(Integer id);

    /**
     * 更新传承人信息
     */
    void updateById(Inheritor inheritor);

    /**
     * 根据ID查询单条记录
     */
    Inheritor selectById(Integer id);

    /**
     * 查询所有记录 (支持按姓名模糊查询，并在底层关联查出非遗项目名称和绑定的账号名称)
     */
    List<Inheritor> selectAll(Inheritor inheritor);

}