package com.lemonteastudio.sms_router.cucumber;

import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.boot.test.context.SpringBootTest;

/*
    Wires the Spring context into Cucumber so step definitions
    can use @Autowired to access Spring beans
*/
@CucumberContextConfiguration
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class CucumberSpringConfiguration {
}
