package org.fcy.domain.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;
import java.io.Serializable;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 舌诊记录表
 * </p>
 *
 * @author fcy
 * @since 2025-11-25
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("tongue_diagnosis")
@Schema(description = "舌诊记录表")
public class TongueDiagnosis implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "舌诊图片URL")
    private String imageUrl;

    @Schema(description = "舌诊结果描述")
    private String diagnosisResult;

    @Schema(description = "中医结论")
    private String tcmConclusion;

    @Schema(description = "体质类型")
    private String bodyType;

    @Schema(description = "调理建议")
    private String advice;

    @Schema(description = "创建时间")
    private LocalDateTime createdAt;
}