package org.fcy.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.fcy.domain.po.*;
import org.fcy.mapper.*;
import org.fcy.service.IFoodService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class FoodServiceImpl extends ServiceImpl<FoodMapper, Food> implements IFoodService {
    private final FoodMapper foodMapper;
    private final FoodSeasonMapper foodSeasonMapper;
    private final FoodMeridianMapper foodMeridianMapper;
    private final FoodNutritionMapper foodNutritionMapper;


    @Override
    public Result<String> createFood(FoodDTO dto) {
        Food food = mapToEntity(dto);
        foodMapper.insert(food);
        saveRelations(food.getId(), dto);
        return Result.success("ok");
    }


    @Override
    public Result<String> updateFood(Long id, FoodDTO dto) {
        Food exists = foodMapper.selectById(id);
        if (exists == null) return Result.error("食材不存在");
        Food food = mapToEntity(dto);
        food.setId(id);
        foodMapper.updateById(food);
        // clear relations
        foodSeasonMapper.delete(new QueryWrapper<FoodSeason>().eq("food_id", id));
        foodMeridianMapper.delete(new QueryWrapper<FoodMeridian>().eq("food_id", id));
        foodNutritionMapper.delete(new QueryWrapper<FoodNutrition>().eq("food_id", id));
        saveRelations(id, dto);
        return Result.success("ok");
    }

    @Override
    public Result<String> deleteFood(Long id) {
        foodSeasonMapper.delete(new QueryWrapper<FoodSeason>().eq("food_id", id));
        foodMeridianMapper.delete(new QueryWrapper<FoodMeridian>().eq("food_id", id));
        foodNutritionMapper.delete(new QueryWrapper<FoodNutrition>().eq("food_id", id));
        foodMapper.deleteById(id);
        return Result.success("ok");
    }

    @Override
    public Result<FoodDetailVO> getFood(Long id) {
        Food food = foodMapper.selectById(id);
        if (food == null) return Result.error("食材不存在");
        FoodDetailVO vo = mapToDetailVO(food);
        vo.seasons = foodSeasonMapper.selectList(new QueryWrapper<FoodSeason>().eq("food_id", id))
                .stream().map(FoodSeason::getSeason).collect(Collectors.toList());
        vo.meridians = foodMeridianMapper.selectList(new QueryWrapper<FoodMeridian>().eq("food_id", id))
                .stream().map(FoodMeridian::getMeridian).collect(Collectors.toList());
        vo.nutritions = foodNutritionMapper.selectList(new QueryWrapper<FoodNutrition>().eq("food_id", id))
                .stream().map(FoodNutrition::getLabel).collect(Collectors.toList());
        return Result.success(vo);
    }

    @Override
    public Result<Page<FoodListItemVO>> listFoods(String keyword, String category, String season, String wuxing, int pageNum, int pageSize) {
        Page<Food> page = new Page<>(pageNum, pageSize);
        QueryWrapper<Food> qw = new QueryWrapper<>();
        
        // 关键词搜索：名称或功效包含关键词
        if (keyword != null && !keyword.trim().isEmpty()) {
            qw.and(wrapper -> wrapper
                .like("name", keyword.trim())
                .or()
                .like("benefits", keyword.trim())
            );
        }
        
        // 分类筛选
        if (category != null && !category.trim().isEmpty()) {
            qw.eq("category", category.trim());
        }
        
        // 五行筛选
        if (wuxing != null && !wuxing.trim().isEmpty()) {
            qw.eq("wuxing", wuxing.trim());
        }
        
        // 季节筛选通过子表
        if (season != null && !season.trim().isEmpty()) {
            List<Long> ids = foodSeasonMapper.selectList(new QueryWrapper<FoodSeason>().eq("season", season.trim()))
                    .stream().map(FoodSeason::getFoodId).distinct().collect(Collectors.toList());
            if (ids.isEmpty()) {
                Page<FoodListItemVO> empty = new Page<>(pageNum, pageSize);
                empty.setTotal(0);
                return Result.success(empty);
            }
            qw.in("id", ids);
        }
        
        // 按名称排序
        qw.orderByAsc("name");
        
        log.info("执行分页查询前 - 页码: {}, 每页: {}, 查询条件: {}", pageNum, pageSize, qw.getTargetSql());
        
        Page<Food> foodPage = foodMapper.selectPage(page, qw);
        
        log.info("分页查询结果 - 当前页: {}, 每页: {}, 总数: {}, 总页数: {}, 当前页记录数: {}", 
                foodPage.getCurrent(), foodPage.getSize(), foodPage.getTotal(), foodPage.getPages(), foodPage.getRecords().size());
        
        Page<FoodListItemVO> voPage = new Page<>(foodPage.getCurrent(), foodPage.getSize(), foodPage.getTotal());
        List<FoodListItemVO> records = foodPage.getRecords().stream().map(this::mapToListItemVO).collect(Collectors.toList());
        voPage.setRecords(records);
        
        log.info("食材列表查询完成 - 关键词: {}, 分类: {}, 季节: {}, 五行: {}, 页码: {}, 每页: {}, 总数: {}, 当前页记录数: {}", 
                keyword, category, season, wuxing, pageNum, pageSize, voPage.getTotal(), records.size());
        
        return Result.success(voPage);
    }

    private Food mapToEntity(FoodDTO dto) {
        Food f = new Food();
        f.setName(dto.name);
        f.setCategory(dto.category);
        f.setCalories(dto.calories);
        f.setBenefits(dto.benefits);
        f.setTcmNature(dto.tcmNature);
        f.setTcmFlavor(dto.tcmFlavor);
        f.setTcmEffect(dto.tcmEffect);
        f.setTcmSuitable(dto.tcmSuitable);
        f.setTcmAvoid(dto.tcmAvoid);
        f.setWuxing(dto.wuxing);
        f.setImage(dto.image);
        return f;
    }

    private FoodListItemVO mapToListItemVO(Food food) {
        FoodListItemVO vo = new FoodListItemVO();
        vo.id = food.getId();
        vo.name = food.getName();
        vo.category = food.getCategory();
        vo.calories = food.getCalories();
        vo.benefits = food.getBenefits();
        vo.tcmNature = food.getTcmNature();
        vo.tcmFlavor = food.getTcmFlavor();
        vo.tcmEffect = food.getTcmEffect();
        vo.tcmSuitable = food.getTcmSuitable();
        vo.tcmAvoid = food.getTcmAvoid();
        vo.wuxing = food.getWuxing();
        vo.image = food.getImage();
        return vo;
    }

    private FoodDetailVO mapToDetailVO(Food food) {
        FoodDetailVO vo = new FoodDetailVO();
        FoodListItemVO base = mapToListItemVO(food);
        vo.id = base.id;
        vo.name = base.name;
        vo.category = base.category;
        vo.calories = base.calories;
        vo.benefits = base.benefits;
        vo.tcmNature = base.tcmNature;
        vo.tcmFlavor = base.tcmFlavor;
        vo.tcmEffect = base.tcmEffect;
        vo.tcmSuitable = base.tcmSuitable;
        vo.tcmAvoid = base.tcmAvoid;
        vo.wuxing = base.wuxing;
        vo.image = base.image;
        return vo;
    }

    private void saveRelations(Long foodId, FoodDTO dto) {
        if (dto.seasons != null) {
            for (String s : dto.seasons) {
                FoodSeason fs = new FoodSeason();
                fs.setFoodId(foodId);
                fs.setSeason(s);
                foodSeasonMapper.insert(fs);
            }
        }
        if (dto.meridians != null) {
            for (String m : dto.meridians) {
                FoodMeridian fm = new FoodMeridian();
                fm.setFoodId(foodId);
                fm.setMeridian(m);
                foodMeridianMapper.insert(fm);
            }
        }
        if (dto.nutritions != null) {
            for (String n : dto.nutritions) {
                FoodNutrition fn = new FoodNutrition();
                fn.setFoodId(foodId);
                fn.setLabel(n);
                foodNutritionMapper.insert(fn);
            }
        }
    }
}





