package com.example.entity;

import java.io.Serializable;

/**
 * 传承人入驻申请实体
 */
public class InheritorApply implements Serializable {
    private static final long serialVersionUID = 1L;

    private Integer id;
    private Integer userId;      // 申请人用户ID
    private Integer inheritorId; // 想要认领的大师档案ID
    private String phone;        // 联系电话
    private String proof;        // 证明材料图片URL
    private String status;       // 状态：待审核、已通过、已驳回
    private String createTime;   // 申请时间

    // 冗余字段用于展示
    private String userName;      // 申请人姓名
    private String inheritorName; // 目标大师姓名

    // Getters and Setters (省略，请按快捷键生成)
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public Integer getInheritorId() { return inheritorId; }
    public void setInheritorId(Integer inheritorId) { this.inheritorId = inheritorId; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getProof() { return proof; }
    public void setProof(String proof) { this.proof = proof; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getCreateTime() { return createTime; }
    public void setCreateTime(String createTime) { this.createTime = createTime; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public String getInheritorName() { return inheritorName; }
    public void setInheritorName(String inheritorName) { this.inheritorName = inheritorName; }
}