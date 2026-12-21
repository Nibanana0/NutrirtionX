package org.fcy.domain.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("favorite_food")
@Schema(description = "用户收藏的食材")
public class Favorite {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long foodId;

    private LocalDateTime createdAt;
}



