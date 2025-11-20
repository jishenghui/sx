package com.jsh.freshProduce;

import com.jsh.freshProduce.utils.BCryptUtil;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class FreshProduceApplicationTests {

    @Test
    void contextLoads() {
        System.out.println(BCryptUtil.encode("123456"));
    }

}
