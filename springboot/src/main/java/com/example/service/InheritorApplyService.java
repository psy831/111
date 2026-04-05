package com.example.service;

import com.example.entity.Inheritor;
import com.example.entity.InheritorApply;
import com.example.mapper.InheritorApplyMapper;
import com.example.mapper.InheritorMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 传承人入驻申请业务逻辑层
 */
@Service
public class InheritorApplyService {

    @Resource
    private InheritorApplyMapper inheritorApplyMapper;

    @Resource
    private InheritorMapper inheritorMapper;

    /**
     * 新增申请 (用户前台调用)
     */
    public void add(InheritorApply inheritorApply) {
        inheritorApply.setStatus("待审核");
        inheritorApplyMapper.insert(inheritorApply);
    }

    /**
     * 删除申请
     */
    public void deleteById(Integer id) {
        inheritorApplyMapper.deleteById(id);
    }

    /**
     * 审核通过核心逻辑
     */
    @Transactional
    public void approve(InheritorApply apply) {
        // 1. 更新申请表状态
        apply.setStatus("已通过");
        inheritorApplyMapper.updateById(apply);

        // 2. 联动更新传承人档案表，绑定用户ID
        Inheritor inheritor = new Inheritor();
        inheritor.setId(apply.getInheritorId());
        inheritor.setUserId(apply.getUserId());
        // 调用我们之前写好的 InheritorMapper 的更新方法
        inheritorMapper.updateById(inheritor);
    }

    /**
     * 审核驳回逻辑
     */
    public void reject(InheritorApply apply) {
        apply.setStatus("已驳回");
        inheritorApplyMapper.updateById(apply);
    }

    /**
     * 分页查询申请列表 (管理端使用)
     */
    public PageInfo<InheritorApply> selectPage(InheritorApply inheritorApply, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<InheritorApply> list = inheritorApplyMapper.selectAll(inheritorApply);
        return PageInfo.of(list);
    }

    /**
     * 查询所有申请 (前台查询我的认领轨迹使用)
     */
    public List<InheritorApply> selectAll(InheritorApply inheritorApply) {
        return inheritorApplyMapper.selectAll(inheritorApply);
    }
}