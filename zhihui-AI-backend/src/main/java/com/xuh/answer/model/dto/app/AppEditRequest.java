package com.xuh.answer.model.dto.app;

import lombok.Data;

import java.io.Serializable;

/**
 * 编辑应用请求
 *
 * @author <a href="https://github.com/Ilovepanda-zqyxh">程序员鱼�?/a>
 * @from <a href="https://www.code-nav.cn">编程导航学习�?/a>
 */
@Data
public class AppEditRequest implements Serializable {
    /**
     * id
     */
    private Long id;

    /**
     * 应用�?
     */
    private String appName;

    /**
     * 应用描述
     */
    private String appDesc;

    /**
     * 应用图标
     */
    private String appIcon;

    /**
     * 应用类型�?-得分类，1-测评类）
     */
    private Integer appType;

    /**
     * 评分策略�?-自定义，1-AI�?     */
    private Integer scoringStrategy;

    /**
     * 是否隐私保护�?-公开�?-仅本人可见）
     */
    private Integer privateResult;

    private static final long serialVersionUID = 1L;
}