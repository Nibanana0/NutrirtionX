package org.fcy.domain.vo;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class RecommendationResultVO {
    private List<Item> recommends;
    private List<Item> avoids;

    @Data
    public static class Item {
        private Long foodId;
        private String name;
        private String image;
        private String calories;
        private String benefits;
        private String tcmNature;
        private String tcmFlavor;
        private String tcmEffect;
        private String tcmSuitable;
        private String tcmAvoid;
        private String wuxing;
        private String reason;
        private String itemType; // recommend | avoid
        private LocalDate recommendationDate;
    }
}


