package com.xuh.answer.utils;

import org.apache.commons.lang3.StringUtils;

/**
 * SQL 工具
 *
 * @author <a href="https://github.com/Ilovepanda-zqyxh">程序员鱼�?/a>
 * @from <a href="https://github.com/Ilovepanda-zqyxh">GitHub</a>
 */
public class SqlUtils {

    /**
     * 校验排序字段是否合法（防�?SQL 注入�?     *
     * @param sortField
     * @return
     */
    public static boolean validSortField(String sortField) {
        if (StringUtils.isBlank(sortField)) {
            return false;
        }
        return !StringUtils.containsAny(sortField, "=", "(", ")", " ");
    }
}
