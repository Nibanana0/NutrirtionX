package org.fcy.domain.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.io.Serializable;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 舌诊特征表
 * </p>
 *
 * @author fcy
 * @since 2025-11-25
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("tongue_features")
@Schema(description = "舌诊特征表")
public class TongueFeatures implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "舌诊记录ID")
    private Long diagnosisId;

    @Schema(description = "舌色")
    private String tongueColor;

    @Schema(description = "舌形")
    private String tongueShape;

    @Schema(description = "苔色")
    private String coatingColor;

    @Schema(description = "苔厚薄")
    private String coatingThickness;

    @Schema(description = "润燥")
    private String tongueMoisture;
}