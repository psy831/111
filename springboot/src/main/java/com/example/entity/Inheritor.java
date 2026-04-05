package com.example.entity;

import java.io.Serializable;

/**
 * 活态传承人实体类
 */
public class Inheritor implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private Integer id;

    /** 传承人姓名 */
    private String name;

    /** 传承人照片/头像 */
    private String avatar;

    /** 关联的非遗项目ID */
    private Integer heritageId;

    /** 绑定的系统普通用户ID (为空代表未入驻) */
    private Integer userId;

    /** 座右铭或一句话简介 */
    private String motto;

    /** 生平详细介绍(图文富文本) */
    private String content;

    /** 技艺展示视频链接 */
    private String videoUrl;

    /** 创建时间 */
    private String createTime;

    // ----- 以下为非数据库字段，用于前端连表展示查询结果 -----
    private String heritageName; // 关联的非遗项目名称
    private String userName;     // 绑定的系统账号名称

    // --- Getters and Setters ---

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public Integer getHeritageId() {
        return heritageId;
    }

    public void setHeritageId(Integer heritageId) {
        this.heritageId = heritageId;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getMotto() {
        return motto;
    }

    public void setMotto(String motto) {
        this.motto = motto;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getVideoUrl() {
        return videoUrl;
    }

    public void setVideoUrl(String videoUrl) {
        this.videoUrl = videoUrl;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    public String getHeritageName() {
        return heritageName;
    }

    public void setHeritageName(String heritageName) {
        this.heritageName = heritageName;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }
}