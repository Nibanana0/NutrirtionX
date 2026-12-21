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
 * 舌诊报告表
 * </p>
 *
 * @author fcy
 * @since 2025-11-25
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("tongue_report")
@Schema(description = "舌诊报告表")
public class TongueReport implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "舌诊记录ID")
    private Long diagnosisId;

    @Schema(description = "总体分析")
    private String summary;

    @Schema(description = "相关症状")
    private String symptoms;

    @Schema(description = "调理建议")
    private String recommendations;

    @Schema(description = "创建时间")
    private LocalDateTime createdAt;
}