package org.fcy.domain.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.io.Serializable;
import java.math.BigDecimal;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 舌诊标注表
 * </p>
 *
 * @author fcy
 * @since 2025-11-25
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("tongue_annotation")
@Schema(description = "舌诊标注表")
public class TongueAnnotation implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "舌诊记录ID")
    private Long diagnosisId;

    @Schema(description = "标注X坐标(0-1范围)")
    private BigDecimal positionX;

    @Schema(description = "标注Y坐标(0-1范围)")
    private BigDecimal positionY;

    @Schema(description = "区域名称(舌尖/舌中/舌根/舌边)")
    private String region;

    @Schema(description = "标注描述")
    private String description;
}