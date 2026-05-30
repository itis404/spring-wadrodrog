package ru.itis.hungryfeed.web.advice;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalModelAttributes {

    @Value("${spring.application.name}")
    private String appName;

    @ModelAttribute("appName")
    public String getAppName() {
        return appName;
    }
}
