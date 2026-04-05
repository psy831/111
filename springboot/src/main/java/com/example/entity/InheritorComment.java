package com.example.entity;

import java.io.Serializable;

/**
 * 师徒问答实体类
 */
public class InheritorComment implements Serializable {
    private static final long serialVersionUID = 1L;

    private Integer id;
    private Integer inheritorId;
    private Integer userId;
    private String content;
    private String createTime;
    private String replyContent;
    private String replyTime;

    // 前端展示需要的连表字段
    private String userName;
    private String userAvatar;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getInheritorId() { return inheritorId; }
    public void setInheritorId(Integer inheritorId) { this.inheritorId = inheritorId; }
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getCreateTime() { return createTime; }
    public void setCreateTime(String createTime) { this.createTime = createTime; }
    public String getReplyContent() { return replyContent; }
    public void setReplyContent(String replyContent) { this.replyContent = replyContent; }
    public String getReplyTime() { return replyTime; }
    public void setReplyTime(String replyTime) { this.replyTime = replyTime; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public String getUserAvatar() { return userAvatar; }
    public void setUserAvatar(String userAvatar) { this.userAvatar = userAvatar; }
}