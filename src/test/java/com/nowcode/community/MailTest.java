package com.nowcode.community;

import com.nowcode.community.util.MailClient;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

@SpringBootTest
public class MailTest
{
    @Autowired
    private MailClient client;

    @Autowired
    private TemplateEngine templateEngine;

    @Test
    public void sendmailTest(){
        client.sendMail("anlei@mail2.sysu.edu.cn", "注册验证码", "您的验证码是 8848");
    }
    @Test
    public void sendmailTestHtml(){
        Context context = new Context();
        context.setVariable("username","anlei");
        String content=templateEngine.process("/mail/demo",context);
        client.sendMail("anlei@mail2.sysu.edu.cn", "注册验证码", content);
    }

}
