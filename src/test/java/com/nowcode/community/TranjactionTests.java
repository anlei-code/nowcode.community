package com.nowcode.community;

import com.nowcode.community.service.AlphaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class TranjactionTests {
    @Autowired
    private AlphaService alphaService;
    @Test
    public void testSave1(){
        Object obj = alphaService.save1();
        System.out.println(obj.toString());
    }

    @Test
    public void testSave2(){
        Object obj = alphaService.save2();
        System.out.println(obj.toString());
    }
}
