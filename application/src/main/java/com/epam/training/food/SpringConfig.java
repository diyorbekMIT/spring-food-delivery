package com.epam.training.food;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

@PropertySource("classpath:application.properties")
@ComponentScan({"com.epam.training.food", "com.epam.training.food.service", "com.epam.training.food.data"})
public class SpringConfig {
}
