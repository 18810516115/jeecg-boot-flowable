package org.jeecg.modules.flowable.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * <p>返回值<p>
 *
 * @author Tony
 * @date 2021-04-03
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "返回值")
public class FlowResultDto implements Serializable {

    @Schema(description = "返回状态")
    private String status;

    @Schema(description = "返回内容")
    private String content;
}
