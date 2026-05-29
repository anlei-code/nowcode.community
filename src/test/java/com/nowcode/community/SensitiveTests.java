package com.nowcode.community;

import com.nowcode.community.util.SensitiveFilter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class SensitiveTests {
    @Autowired
    private SensitiveFilter sensitiveFilter;

    @Test
    public void test(){
        String text ="我喜欢赌博，喜欢吸毒，喜欢*色*情";
        String result = sensitiveFilter.filter(text);
        System.out.println(result);
    }
}
