package org.fcy.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.fcy.domain.po.UserHealthInfo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * <p>
 * 用户健康信息表 Mapper 接口
 * </p>
 *
 * @author fcy
 * @since 2025-11-04
 */
@Mapper
public interface UserHealthMapper extends BaseMapper<UserHealthInfo> {

}
