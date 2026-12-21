package org.fcy.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.fcy.domain.po.Result;
import org.fcy.domain.po.User;
import org.fcy.mapper.UserMapper;
import org.fcy.service.IUserService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.fcy.utils.AliOssUtil;
import org.fcy.utils.JwtUtil;
import org.fcy.utils.Md5Util;
import org.fcy.utils.UserContext;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.TimeUnit;

/**
 * <p>
 * 用户基本信息表 服务实现类
 * </p>
 *
 * @author fcy
 * @since 2025-10-27
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements IUserService {
    private final UserMapper userMapper;
    private final StringRedisTemplate stringRedisTemplate;
    /**
     * 用户注册
     * @param username 用户名
     * @param password 密码
     * @return
     */
    @Override
    public Result<String> register(String username, String password) {
        String md5Password = Md5Util.getMD5String(password);
        User user = new User();
        user.setUsername(username);
        user.setPasswordHash(md5Password);
        //生成随机数
        int num = (int)(Math.random() * 100000);
        String email = String.valueOf(num);
        user.setEmail(email);
        userMapper.insert(user);
        log.info("用户注册成功");
        return Result.success("注册成功");

    }
    /**
     * 用户登录
     *
     * @param username 用户名
     * @param password 密码
     * @return
     */
    @Override
    public Result<String> login(String username, String password) {
        log.info("开始登录校验，username={}", username);
        //判断用户名是否存在
        QueryWrapper<User> wrapper = new QueryWrapper<org.fcy.domain.po.User>()
                .eq("username", username);
        User user = userMapper.selectOne(wrapper);
        if (user == null) {
            log.warn("登录失败：用户名不存在，username={}", username);
            return Result.error("用户名不存在");
        }
        boolean passOk = Md5Util.checkPassword(password, user.getPasswordHash());
        if (!passOk) {
            log.warn("登录失败：密码错误，userId={}", user.getUserId());
            return Result.error("密码错误");
        }
        //生成 token
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", user.getUserId());
        claims.put("username", user.getUsername());
        String token = JwtUtil.genToken(claims);
        //存入redis
        stringRedisTemplate.opsForValue().set(token, token, 12, TimeUnit.HOURS);
        log.info("用户登录成功，userId={}，token已写入Redis（12h）", user.getUserId());
        return Result.success(token);
    }
    /**
     * 修改用户名
     *
     * @param username 用户名
     * @return
     */
    @Override
    public Result<String> updateName(String username) {
        Long userId = UserContext.getUserId();
        User one = lambdaQuery()
                .eq(User::getUserId, userId)
                .one();
        one.setUsername(username);
        updateById(one);
        log.info("修改用户名成功{}", one.getUsername());
        return Result.success("修改成功");

    }
    /**
     * 修改密码
     *
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     * @return
     */
    @Override
    public Result<String> updatePassword(String oldPassword,String newPassword) {
        Long userId = UserContext.getUserId();
        User one = lambdaQuery()
                .eq(User::getUserId, userId)
                .one();
        if(!Md5Util.checkPassword(oldPassword,one.getPasswordHash())){
            return Result.error("旧密码错误");
        };
        one.setPasswordHash(Md5Util.getMD5String(newPassword));
        updateById(one);
        log.info("修改密码成功");
        return Result.success("修改成功");
    }
    /**
     * 用户登出
     *
     * @return
     */
    @Override
    public Result<String> logout() {
        try {
            // 从请求头获取token
            HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
            String token = request.getHeader("Authorization");
            
            if (token == null || token.trim().isEmpty()) {
                return Result.error("未找到token信息");
            }
            
            // 如果token以Bearer开头，移除Bearer前缀
            if (token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            
            // 验证token格式
            if (token.trim().isEmpty()) {
                return Result.error("token格式不正确");
            }
            
            // 从Redis中删除token
            Boolean deleted = stringRedisTemplate.delete(token);
            
            if (Boolean.TRUE.equals(deleted)) {
                log.info("用户退出登录成功，token已从Redis删除");
                return Result.success("退出登录成功");
            } else {
                log.warn("用户退出登录失败，token在Redis中不存在或已过期");
                return Result.error("退出登录失败，token已过期或不存在");
            }
            
        } catch (Exception e) {
            log.error("退出登录异常: {}", e.getMessage(), e);
            return Result.error("退出登录异常: " + e.getMessage());
        }
    }
    /**
     * 上传用户头像
     *
     * @param file 文件
     * @return
     */
    @Override
    public Result<String> uploadAvatar(MultipartFile file) {
        try {
            Long userId = UserContext.getUserId();
            User user = lambdaQuery()
                    .eq(User::getUserId, userId)
                    .one();
            if (user == null) {
                return Result.error("用户不存在");
            }

            String originalFilename = file.getOriginalFilename();
            String fileName = java.util.UUID.randomUUID().toString() + "." + originalFilename;
            String url = AliOssUtil.uploadFile(fileName, file.getInputStream());

            user.setAvatar(url);
            updateById(user);
            log.info("用户头像更新成功, url={}", url);
            return Result.success(url);
        } catch (Exception e) {
            log.error("上传头像失败: {}", e.getMessage(), e);
            return Result.error("上传头像失败: " + e.getMessage());
        }
    }
    /**
     * 获取用户头像
     *
     * @return
     */
    @Override
    public Result<String> getAvatar() {
        Long userId = UserContext.getUserId();
        User user = lambdaQuery()
                .eq(User::getUserId, userId)
                .one();
        return Result.success(user.getAvatar());
    }


}
