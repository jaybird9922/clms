/*
 * Portions of this file were generated with Claude (Anthropic), an AI assistant,
 * and integrated into the project by the SXFT15 team. See README.md, "AI assistance".
 */
package edu.arizona.clms.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** Registers the sign-in interceptor on every page except the login page and static files. */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final SessionAuthInterceptor auth;

    public WebConfig(SessionAuthInterceptor auth) {
        this.auth = auth;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(auth)
                .addPathPatterns("/**")
                .excludePathPatterns("/login", "/css/**", "/fonts/**", "/js/**", "/error", "/favicon.ico");
    }
}
