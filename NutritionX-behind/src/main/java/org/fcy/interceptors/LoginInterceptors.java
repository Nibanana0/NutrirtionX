package org.fcy.interceptors;

import org.fcy.utils.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

import org.fcy.utils.UserContext;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Map;

//创建登录拦截器
@Slf4j
@Component
public class LoginInterceptors implements HandlerInterceptor {
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {

        //获取请求头token并处理可能的Bearer前缀
        String token = request.getHeader("Authorization");
        log.info("原始Authorization头: {}", token);
        
        // 如果token以Bearer开头，移除Bearer前缀
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            log.info("移除Bearer前缀后的token: {}", token);
        } else if (token == null) {
            log.error("Authorization头完全缺失");
        } else {
            log.info("Token不以Bearer开头，直接使用: {}", token);
        }
        //验证 token
        try {
            String redisToken = stringRedisTemplate.opsForValue().get(token);
            log.info("redisToken:{}",redisToken);
            if(redisToken == null){
                throw new RuntimeException("Token not found in Redis");

            }
            Map<String, Object> claims = JwtUtil.parseToken(token);
            log.info("解析的claims: {}", claims);
            // 直接设置用户ID到上下文
            Object idObj = claims.get("id");
            log.info("用户ID对象: {}", idObj);
            if (idObj != null) {
                if (idObj instanceof Long) {
                    UserContext.setUserId((Long) idObj);
                } else if (idObj instanceof Integer) {
                    UserContext.setUserId(((Integer) idObj).longValue());
                } else {
                    // 处理其他类型
                    UserContext.setUserId(Long.parseLong(idObj.toString()));
                }
                log.info("设置用户ID到上下文成功: {}", UserContext.getUserId());
            } else {
                log.error("未能从token中获取用户ID");
            }

            //放行，如果没拿到token会捕捉异常
            return true;
        }catch (Exception e) {
            //设置响应状态码
            response.setStatus(401);
            return false;
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        UserContext.clear();
    }
}
