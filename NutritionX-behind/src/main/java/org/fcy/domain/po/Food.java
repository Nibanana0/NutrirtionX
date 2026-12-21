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

@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("food")
@Schema(description = "食材表")
public class Food implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "食材名称")
    private String name;

    @Schema(description = "分类：蔬菜/水果/水产/肉类/蛋类")
    private String category;

    @Schema(description = "热量显示，如 23千卡/100g")
    private String calories;

    @Schema(description = "简要功效文案")
    private String benefits;

    @Schema(description = "性：寒/凉/平/温/热")
    private String tcmNature;

    @Schema(description = "味：甘/辛/酸 等")
    private String tcmFlavor;

    @Schema(description = "中医功效描述")
    private String tcmEffect;

    @Schema(description = "适宜人群")
    private String tcmSuitable;

    @Schema(description = "禁忌/慎食")
    private String tcmAvoid;

    @Schema(description = "五行：木/火/土/金/水")
    private String wuxing;

    @Schema(description = "图片URL")
    private String image;

    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;
}


