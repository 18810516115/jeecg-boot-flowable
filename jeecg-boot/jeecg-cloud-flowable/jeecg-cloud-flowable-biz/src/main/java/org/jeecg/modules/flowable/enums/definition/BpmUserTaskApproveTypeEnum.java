package org.jeecg.modules.flowable.enums.definition;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.jeecg.modules.flowable.enums.ArrayValuable;
import java.util.Arrays;

/**
 * 用户任务的审批类型枚举
 *
 * @author maoxy
 */
@Getter
@AllArgsConstructor
public enum BpmUserTaskApproveTypeEnum implements ArrayValuable<Integer> {

    USER(1), // 人工审批
    AUTO_APPROVE(2), // 自动通过
    AUTO_REJECT(3); // 自动拒绝

    public static final Integer[] ARRAYS = Arrays.stream(values()).map(BpmUserTaskApproveTypeEnum::getType).toArray(Integer[]::new);

    private final Integer type;

    @Override
    public Integer[] array() {
        return ARRAYS;
    }

}
