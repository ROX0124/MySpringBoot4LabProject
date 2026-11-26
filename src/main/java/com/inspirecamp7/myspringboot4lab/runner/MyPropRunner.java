package com.inspirecamp7.myspringboot4lab.runner;

import com.inspirecamp7.myspringboot4lab.config.MyEnvironment;
import com.inspirecamp7.myspringboot4lab.properties.MyPropProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class MyPropRunner implements ApplicationRunner {

    @Value("${myprop.username}")
    private String username;

    @Value("${myprop.port}")
    private int port;

    @Autowired
    private MyPropProperties myPropProperties;

    @Autowired
    private MyEnvironment myEnvironment;

    private final Logger logger =
            LoggerFactory.getLogger(MyPropRunner.class);

    @Override
    public void run(ApplicationArguments args) throws Exception {

        logger.debug("====================");
        logger.debug("username : {}", username);
        logger.debug("port : {}", port);
        logger.debug("====================");

        logger.info("ConfigurationProperties username : {}",
                myPropProperties.getUsername());

        logger.info("ConfigurationProperties port : {}",
                myPropProperties.getPort());

        logger.info("현재 실행 환경 : {}",
                myEnvironment.getMode());

        logger.info("MyEnvironment : {}", myEnvironment);
    }
}