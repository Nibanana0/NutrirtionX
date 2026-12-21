package org.fcy.service;

import org.fcy.domain.po.Result;
import org.fcy.domain.po.UserHealthInfo;
import com.baomidou.mybatisplus.extension.service.IService;
import org.fcy.domain.vo.HealthInfoVO;


/**
 * <p>
 * 用户健康信息表 服务类
 * </p>
 *
 * @author fcy
 * @since 2025-11-04
 */
public interface IUserHealthService extends IService<UserHealthInfo> {

    Result<String> createHealthInfo(UserHealthInfo userHealthInfo);

    Result<HealthInfoVO> getHealth();

    // 新增：按用户ID获取健康信息
    Result<HealthInfoVO> getHealthByUserId(Long userId);
}
