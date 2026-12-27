package com.sellerops.config;

import jakarta.servlet.ServletContext;
import org.springframework.security.web.context.AbstractSecurityWebApplicationInitializer;
import org.springframework.web.filter.CharacterEncodingFilter;

/** Puts the UTF-8 filter first and the Spring Security filter after it. */
public class SecurityInitializer extends AbstractSecurityWebApplicationInitializer {

    @Override
    protected void beforeSpringSecurityFilterChain(ServletContext servletContext) {
        insertFilters(servletContext, new CharacterEncodingFilter("UTF-8", true));
    }

    @Override
    protected boolean enableHttpSessionEventPublisher() {
        return true;
    }
}
