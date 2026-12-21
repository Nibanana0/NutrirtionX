package org.fcy.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.fcy.domain.po.Favorite;
import org.fcy.domain.po.Result;
import org.fcy.domain.vo.FavoriteVO;

import java.util.List;

public interface IFavoriteService extends IService<Favorite> {

    Result<String> addFavorite(Long foodId);

    Result<String> removeFavorite(Long foodId);

    Result<List<FavoriteVO>> listFavorites(Long userId);
}



