package org.fcy.service;

import org.fcy.domain.po.Result;
import org.fcy.domain.po.UserHealthInfo;
import org.fcy.domain.vo.RecommendationResultVO;

import java.util.List;

public interface IRecommendationAppService {

    Result<List<String>> generate(UserHealthInfo healthInfo);

    Result<RecommendationResultVO> latest(Long userId, String dateStr);
}


