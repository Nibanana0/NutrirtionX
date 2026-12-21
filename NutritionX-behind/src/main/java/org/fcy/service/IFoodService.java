package org.fcy.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import org.fcy.domain.po.Food;
import org.fcy.domain.po.Result;

import java.util.List;

public interface IFoodService extends IService<Food> {

    Result<String> createFood(FoodDTO dto);

    Result<String> updateFood(Long id, FoodDTO dto);

    Result<String> deleteFood(Long id);

    Result<FoodDetailVO> getFood(Long id);

    Result<Page<FoodListItemVO>> listFoods(String keyword, String category, String season, String wuxing, int pageNum, int pageSize);

    class FoodDTO {
        public String name;
        public String category;
        public String calories;
        public String benefits;
        public String tcmNature;
        public String tcmFlavor;
        public String tcmEffect;
        public String tcmSuitable;
        public String tcmAvoid;
        public String wuxing;
        public String image;
        public List<String> seasons;
        public List<String> meridians;
        public List<String> nutritions;
    }

    class FoodDetailVO extends FoodListItemVO {
        public List<String> seasons;
        public List<String> meridians;
        public List<String> nutritions;
    }

    class FoodListItemVO {
        public Long id;
        public String name;
        public String category;
        public String calories;
        public String benefits;
        public String tcmNature;
        public String tcmFlavor;
        public String tcmEffect;
        public String tcmSuitable;
        public String tcmAvoid;
        public String wuxing;
        public String image;
    }
}





