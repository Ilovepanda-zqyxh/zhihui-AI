package com.xuh.answer.model.vo;

import java.io.Serializable;
import java.util.Date;
import lombok.Data;

/**
 * 已登录用户视图（脱敏�? *
 * @author <a href="https://github.com/Ilovepanda-zqyxh">程序员鱼�?/a>
 * @from <a href="https://github.com/Ilovepanda-zqyxh">GitHub</a>
 **/
@Data
public class LoginUserVO implements Serializable {

    /**
     * 用户 id
     */
    private Long id;

    /**
     * 用户昵称
     */
    private String userName;

    /**
     * 用户头像
     */
    private String userAvatar;

    /**
     * 用户简�?     */
    private String userProfile;

    /**
     * 用户角色：user/admin/ban
     */
    private String userRole;

    /**
     * 剩余AI调用次数
     */
    private Integer remainQuota;

    /**
     * 是否配置了API Key
     */
    private Boolean hasApiKey;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;

    private static final long serialVersionUID = 1L;
}