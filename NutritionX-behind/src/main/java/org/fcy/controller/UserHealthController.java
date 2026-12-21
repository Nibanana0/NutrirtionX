package org.fcy.controller;


import lombok.RequiredArgsConstructor;
import org.fcy.domain.po.Result;
import org.fcy.domain.po.UserHealthInfo;
import org.fcy.domain.vo.HealthInfoVO;
import org.fcy.service.IUserHealthService;
import org.springframework.web.bind.annotation.*;

/**
 * <p>
 * 用户健康信息表 前端控制器
 * </p>
 *
 * @author fcy
 * @since 2025-11-04
 */
@RestController
@RequestMapping("/user-health")
@RequiredArgsConstructor
public class UserHealthController {
    private final IUserHealthService userHealthService;
    /**
     * 创建用户健康信息
     *
     * @param userHealthInfo 用户健康信息
     * @return
     */
    @PostMapping("/health-info")
    public Result<String> createHealthInfo(@RequestBody UserHealthInfo userHealthInfo) {
        return userHealthService.createHealthInfo(userHealthInfo);
    }
    /**
     * 获取用户健康信息
     *
     * @return
     */
    @GetMapping("/getHealth")
    public Result<HealthInfoVO> getHealth(){
        return userHealthService.getHealth();
    }

    /**
     * 新增：按用户ID获取健康信息（便于前端在指定用户上下文中渲染）
     */
    @GetMapping("/byUser")
    public Result<HealthInfoVO> getHealthByUser(@RequestParam("userId") Long userId) {
        return userHealthService.getHealthByUserId(userId);
    }
}
