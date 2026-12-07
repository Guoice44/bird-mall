package com.guoxiaopeng.springboot.security;

import com.guoxiaopeng.springboot.common.constant.UserStatus;
import com.guoxiaopeng.springboot.common.exception.BizException;
import com.guoxiaopeng.springboot.common.util.JwtUtils;
import com.guoxiaopeng.springboot.module.user.entity.SysUser;
import com.guoxiaopeng.springboot.module.user.mapper.SysUserMapper;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Arrays;

/**
 * JWT 鉴权拦截器。
 *
 * <p>替代原来的 Servlet {@code TokenFilter}。旧方案的三个问题：
 * <ol>
 *   <li>对所有请求（包括静态资源、商品浏览）强制要求 token，未登录用户连首页都打不开；</li>
 *   <li>401 时只 setStatus，不返回 JSON，前端拿不到错误提示；</li>
 *   <li>在过滤器里手写 CORS 头，和 Spring 的 CORS 配置重复、互相覆盖。</li>
 * </ol>
 *
 * <p>新方案：基于 {@link HandlerMethod} 注解驱动——
 * {@link PublicApi} 放行，{@link RequireRole} 校验角色，其余接口要求登录。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthInterceptor implements HandlerInterceptor {

    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtUtils jwtUtils;
    private final SysUserMapper sysUserMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 预检请求直接放行，交给 Spring 的 CORS 处理
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        // 非 Controller 方法（静态资源等）不拦截
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }
        // 公开接口
        if (handlerMethod.hasMethodAnnotation(PublicApi.class)
                || handlerMethod.getBeanType().isAnnotationPresent(PublicApi.class)) {
            return true;
        }

        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith(BEARER_PREFIX)) {
            throw BizException.unauthorized("请先登录");
        }
        LoginUser claimsUser;
        try {
            claimsUser = jwtUtils.parse(header.substring(BEARER_PREFIX.length()).trim());
        } catch (JwtException | IllegalArgumentException e) {
            throw BizException.unauthorized("登录状态已失效，请重新登录");
        }

        // 以数据库中的最新信息为准：防止用户被删除/禁用后仍能凭旧 token 操作
        SysUser user = sysUserMapper.selectById(claimsUser.userId());
        if (user == null) {
            throw BizException.unauthorized("账号不存在，请重新登录");
        }
        if (user.getStatus() == null || user.getStatus() != UserStatus.NORMAL) {
            throw BizException.forbidden("账号已被禁用，请联系管理员");
        }
        LoginUser current = new LoginUser(user.getUserId(), user.getUsername(), user.getRole());
        UserContext.set(current);

        RequireRole requireRole = handlerMethod.getMethodAnnotation(RequireRole.class);
        if (requireRole == null) {
            requireRole = handlerMethod.getBeanType().getAnnotation(RequireRole.class);
        }
        if (requireRole != null && !Arrays.asList(requireRole.value()).contains(current.role())) {
            throw BizException.forbidden("无权限执行该操作");
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        // 线程池复用线程，必须清理 ThreadLocal，否则会造成用户信息串号
        UserContext.clear();
    }
}
