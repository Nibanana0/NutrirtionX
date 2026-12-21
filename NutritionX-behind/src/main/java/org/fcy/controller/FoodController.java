package org.fcy.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.fcy.domain.po.Result;
import org.fcy.service.IFoodService;
import org.fcy.service.IFoodService.FoodDTO;
import org.fcy.service.IFoodService.FoodDetailVO;
import org.fcy.service.IFoodService.FoodListItemVO;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Tag(name = "食材库")
@RestController
@RequestMapping("/foods")
@RequiredArgsConstructor
@Validated
public class FoodController {

    private final IFoodService foodService;

    @Operation(summary = "分页查询食材")
    @GetMapping
    public Result<Page<FoodListItemVO>> list(@RequestParam(value = "keyword", required = false) String keyword,
                                             @RequestParam(value = "category", required = false) String category,
                                             @RequestParam(value = "season", required = false) String season,
                                             @RequestParam(value = "wuxing", required = false) String wuxing,
                                             @RequestParam(value = "pageNum", defaultValue = "1") int pageNum,
                                             @RequestParam(value = "pageSize", defaultValue = "10") int pageSize) {
        return foodService.listFoods(keyword, category, season, wuxing, pageNum, pageSize);
    }

    @Operation(summary = "获取食材详情")
    @GetMapping("/{id}")
    public Result<FoodDetailVO> get(@PathVariable Long id) {
        return foodService.getFood(id);
    }

    @Operation(summary = "创建食材")
    @PostMapping
    public Result<String> create(@RequestBody FoodDTO dto) {
        return foodService.createFood(dto);
    }

    @Operation(summary = "更新食材")
    @PutMapping("/{id}")
    public Result<String> update(@PathVariable Long id, @RequestBody FoodDTO dto) {
        return foodService.updateFood(id, dto);
    }

    @Operation(summary = "删除食材")
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        return foodService.deleteFood(id);
    }
}





