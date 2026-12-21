package org.fcy.controller;

import lombok.RequiredArgsConstructor;
import org.fcy.domain.po.Result;
import org.fcy.domain.vo.FavoriteVO;
import org.fcy.service.IFavoriteService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/favorites")
@RequiredArgsConstructor
public class FavoriteController {

    private final IFavoriteService favoriteService;

    @PostMapping("/{foodId}")
    public Result<String> add(@PathVariable Long foodId) {
        return favoriteService.addFavorite(foodId);
    }

    @DeleteMapping("/{foodId}")
    public Result<String> remove(@PathVariable Long foodId) {
        return favoriteService.removeFavorite(foodId);
    }

    @GetMapping
    public Result<List<FavoriteVO>> list(@RequestParam(value = "userId", required = false) Long userId) {
        return favoriteService.listFavorites(userId);
    }
}



