package org.fcy.domain.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class FavoriteVO {
    private Long foodId;
    private String name;
    private String image;
    private String calories;
    private String tcmNature;
    private String tcmFlavor;
    private String tcmEffect;
    private String tcmSuitable;
    private String tcmAvoid;
    private String wuxing;
    private LocalDateTime favoritedAt;
}



