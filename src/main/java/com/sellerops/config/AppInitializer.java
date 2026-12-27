package com.sellerops.config;

import jakarta.servlet.MultipartConfigElement;
import jakarta.servlet.ServletRegistration;
import org.springframework.web.servlet.support.AbstractAnnotationConfigDispatcherServletInitializer;

/** Tomcat finds this class at startup. It replaces the servlet part of web.xml. */
public class AppInitializer extends AbstractAnnotationConfigDispatcherServletInitializer {

    private static final long MAX_UPLOAD_BYTES = 10L * 1024 * 1024;

    @Override
    protected Class<?>[] getRootConfigClasses() {
        return new Class<?>[] {AppConfig.class};
    }

    @Override
    protected Class<?>[] getServletConfigClasses() {
        return null;
    }

    @Override
    protected String[] getServletMappings() {
        return new String[] {"/"};
    }

    @Override
    protected void customizeRegistration(ServletRegistration.Dynamic registration) {
        // The settlement service enforces the real 5 MB limit with a readable message.
        registration.setMultipartConfig(new MultipartConfigElement("", MAX_UPLOAD_BYTES, MAX_UPLOAD_BYTES, 0));
    }
}
