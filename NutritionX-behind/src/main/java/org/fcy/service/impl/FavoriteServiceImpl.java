package org.fcy.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.fcy.domain.po.Favorite;
import org.fcy.domain.po.Food;
import org.fcy.domain.po.Result;
import org.fcy.domain.vo.FavoriteVO;
import org.fcy.mapper.FavoriteMapper;
import org.fcy.mapper.FoodMapper;
import org.fcy.service.IFavoriteService;
import org.fcy.utils.UserContext;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class FavoriteServiceImpl extends ServiceImpl<FavoriteMapper, Favorite> implements IFavoriteService {

    private final FoodMapper foodMapper;

    @Override
    public Result<String> addFavorite(Long foodId) {
        if (foodId == null) {
            return Result.error("FOOD_ID_REQUIRED");
        }
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return Result.error("UNAUTHORIZED");
        }
        boolean exists = lambdaQuery()
                .eq(Favorite::getUserId, userId)
                .eq(Favorite::getFoodId, foodId)
                .count() > 0;
        if (exists) {
            return Result.success("已收藏");
        }
        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setFoodId(foodId);
        favorite.setCreatedAt(LocalDateTime.now());
        save(favorite);
        return Result.success("收藏成功");
    }

    @Override
    public Result<String> removeFavorite(Long foodId) {
        if (foodId == null) {
            return Result.error("FOOD_ID_REQUIRED");
        }
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return Result.error("UNAUTHORIZED");
        }
        boolean removed = lambdaUpdate()
                .eq(Favorite::getUserId, userId)
                .eq(Favorite::getFoodId, foodId)
                .remove();
        return removed ? Result.success("已取消收藏") : Result.success("未收藏过该食材");
    }

    @Override
    public Result<List<FavoriteVO>> listFavorites(Long userIdParam) {
        // 完全忽略前端传入的 userId 参数，只使用从 token 中获取的 userId（更安全）
        Long userId = UserContext.getUserId();
        log.info("查询收藏列表 - 前端传入的userId参数: {}, 从token获取的userId: {}", userIdParam, userId);
        if (userId == null) {
            log.warn("查询收藏列表失败 - 未获取到用户ID（token中无userId）");
            return Result.error("UNAUTHORIZED");
        }
        log.info("查询收藏列表 - 使用userId: {}", userId);
        List<Favorite> favorites = lambdaQuery()
                .eq(Favorite::getUserId, userId)
                .orderByDesc(Favorite::getCreatedAt)
                .list();
        log.info("查询收藏列表 - 找到 {} 条收藏记录", favorites.size());
        if (favorites.isEmpty()) {
            return Result.success(Collections.emptyList());
        }
        List<Long> foodIds = favorites.stream().map(Favorite::getFoodId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, Food> foodMap = foodIds.isEmpty() ? Collections.emptyMap() : foodMapper.selectBatchIds(foodIds)
                .stream().collect(Collectors.toMap(Food::getId, f -> f, (a, b) -> a));
        List<FavoriteVO> vos = favorites.stream().map(fav -> {
            FavoriteVO vo = new FavoriteVO();
            Food food = fav.getFoodId() != null ? foodMap.get(fav.getFoodId()) : null;
            vo.setFoodId(fav.getFoodId());
            vo.setFavoritedAt(fav.getCreatedAt());
            if (food != null) {
                vo.setName(food.getName());
                vo.setImage(food.getImage());
                vo.setCalories(food.getCalories());
                vo.setTcmNature(food.getTcmNature());
                vo.setTcmFlavor(food.getTcmFlavor());
                vo.setTcmEffect(food.getTcmEffect());
                vo.setTcmSuitable(food.getTcmSuitable());
                vo.setTcmAvoid(food.getTcmAvoid());
                vo.setWuxing(food.getWuxing());
            }
            return vo;
        }).collect(Collectors.toList());
        return Result.success(vos);
    }
}



