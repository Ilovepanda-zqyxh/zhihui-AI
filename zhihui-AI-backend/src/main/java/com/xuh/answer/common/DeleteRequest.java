package com.xuh.answer.common;

import java.io.Serializable;
import lombok.Data;

/**
 * 删除请求
 *
 * @author <a href="https://github.com/Ilovepanda-zqyxh">程序员鱼�?/a>
 * @from <a href="https://github.com/Ilovepanda-zqyxh">GitHub</a>
 */
@Data
public class DeleteRequest implements Serializable {

    /**
     * id
     */
    private Long id;

    private static final long serialVersionUID = 1L;
}