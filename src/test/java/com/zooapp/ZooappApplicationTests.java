package com.zooapp;

import com.zooapp.support.PostgresContainerConfig;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest
@Import(PostgresContainerConfig.class)
class ZooappApplicationTests {

    @Test
    void contextLoads() {}
}
