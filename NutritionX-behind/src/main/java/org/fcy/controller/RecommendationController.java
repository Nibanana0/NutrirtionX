package org.fcy.controller;

import lombok.RequiredArgsConstructor;
import org.fcy.domain.po.Result;
import org.fcy.domain.po.UserHealthInfo;
import org.fcy.domain.vo.RecommendationResultVO;
import org.fcy.service.IRecommendationAppService;
import org.fcy.utils.UserContext;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/recommendations")
@RequiredArgsConstructor
@Validated
public class RecommendationController {

    private final IRecommendationAppService recommendationAppService;

    @PostMapping("/generate")
    public Result<List<String>> generate(@RequestBody UserHealthInfo healthInfo) {
        return recommendationAppService.generate(healthInfo);
    }

    /**
     * 获取用户指定日期（默认当天）的 3 推荐 + 3 避免，联表返回食材详情与理由。
     * 用户ID从登录上下文获取，确保安全性。
     */
    @GetMapping("/latest")
    public Result<RecommendationResultVO> latest(@RequestParam(value = "date", required = false) String dateStr) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return Result.error("UNAUTHORIZED");
        }
        return recommendationAppService.latest(userId, dateStr);
    }
}



