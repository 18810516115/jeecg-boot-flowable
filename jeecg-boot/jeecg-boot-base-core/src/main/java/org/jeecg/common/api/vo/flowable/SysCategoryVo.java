package org.jeecg.common.api.vo.flowable;

import lombok.Data;

/**
 *流程分类
 *@author PanMeiCheng
 *@date 2021/11/25
 *@version 1.0
 */
@Data
public class SysCategoryVo {
    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    private String code;

    /**
     * 分类名称
     */
    private String name;
}
