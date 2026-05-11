package com.qust.interceptor;

import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.qust.util.ThreadLocalUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.net.URLDecoder;

/**
 * @author dpter
 * @createDate 2022/5/8
 * @description
 */
@Component
@Slf4j
public class HeaderHandlerInterceptor implements HandlerInterceptor {

    /**
     * 从请求头中解码出department并放入ThreadLocal
     * @param request
     * @param response
     * @param handler
     * @return
     * @throws Exception
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String department = request.getHeader("department");
        if(StringUtils.isNotEmpty(department)){
            // 放到ThreadLocal中 后续直接从中获取
            ThreadLocalUtil.set("department", URLDecoder.decode(department,"UTF-8"));
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        ThreadLocalUtil.remove("department");
    }
}
