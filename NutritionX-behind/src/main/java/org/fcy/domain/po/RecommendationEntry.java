package org.fcy.domain.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("recommendation_entry")
public class RecommendationEntry {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String foodName;
    private String itemType; // recommend | avoid
    private String reason;
    private Long foodId;
    private LocalDate recommendationDate;
    private LocalDateTime createdAt;
}


