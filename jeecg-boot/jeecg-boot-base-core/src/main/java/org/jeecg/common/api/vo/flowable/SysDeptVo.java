package org.jeecg.common.api.vo.flowable;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class SysDeptVo {
    private String id;

    private String name;

    private String parentId;

    private String leaderUserId;

    private Integer status;
}
