package org.fcy.domain.vo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@Schema(description = "简要健康信息")
public class HealthInfoVO {
    @Schema(description = "性别")
    private String gender;
    @Schema(description = "年龄")
    private Integer age;
    @Schema(description = "身高cm")
    private Float height;
    @Schema(description = "体重kg")
    private Float weight;
    @Schema(description = "症状")
    private String symptoms;
    @Schema(description = "用药")
    private String medications;
    @Schema(description = "慢性病")
    private String chronicDiseases;
    @Schema(description = "食物禁忌/过敏")
    private String allergies;
}
