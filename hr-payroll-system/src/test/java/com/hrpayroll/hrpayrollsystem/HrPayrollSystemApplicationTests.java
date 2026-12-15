package com.hrpayroll.hrpayrollsystem;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(
    properties = {
        "spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver"
    }
)
class HrPayrollSystemApplicationTests {

	@Test
	void contextLoads() {
	}

}
