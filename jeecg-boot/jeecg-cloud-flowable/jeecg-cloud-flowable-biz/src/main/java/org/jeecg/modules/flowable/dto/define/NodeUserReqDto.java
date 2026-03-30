package org.jeecg.modules.flowable.dto.define;

import lombok.Data;

@Data
public class NodeUserReqDto {
    private String nodeId;

    private String procDefId;

    private String userIds;

    private String roleIds;

    private String departmentIds;

    private String departmentManageIds;

    private String formVariables;

    private Boolean chooseDepHeader;

    private Boolean chooseSponsor;

    //根据发起人的部门来定角色人员
    private Boolean bySponsorDept;

    private Boolean bySponsorDivision;
}
