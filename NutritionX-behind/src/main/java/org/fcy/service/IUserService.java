package org.fcy.service;

import jakarta.validation.constraints.Pattern;
import org.fcy.domain.po.Result;
import org.fcy.domain.po.User;
import com.baomidou.mybatisplus.extension.service.IService;
import org.fcy.domain.po.UserHealthInfo;
import org.springframework.web.multipart.MultipartFile;

/**
 * <p>
 * 用户基本信息表 服务类
 * </p>
 *
 * @author fcy
 * @since 2025-10-27
 */
public interface IUserService extends IService<User> {

    Result<String> register(String username,  String password);

    Result<String> login(String username, String password);


    Result<String> updateName(@Pattern(regexp = "^[a-zA-Z0-9_-]{3,16}$") String username);

    Result<String> updatePassword(String oldPassword,String newPassword);

    Result<String> logout();

    Result<String> uploadAvatar(MultipartFile file);

    Result<String> getAvatar();
}
