package edu.nuc.powerimsback.config;

import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpUtil;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class SaTokenConfiguration implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new SaInterceptor(handler -> SaRouter.match("/**")
                .notMatch("/api/auth/login")
                .notMatch("/api/health")
                .notMatch("/swagger-ui.html")
                .notMatch("/swagger-ui/**")
                .notMatch("/v3/api-docs/**")
                .check(r -> StpUtil.checkLogin())))
            .addPathPatterns("/**");
    }
}
