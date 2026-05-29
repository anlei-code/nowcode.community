package com.nowcode.community;


import com.nowcode.community.dao.DisscussPostMapper;
import com.nowcode.community.dao.LoginTicketMapper;
import com.nowcode.community.dao.UserMapper;
import com.nowcode.community.entity.DiscussPost;
import com.nowcode.community.entity.LoginTicket;
import com.nowcode.community.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Date;
import java.util.List;

@SpringBootTest
public class MapperTests {
    @Autowired
    private UserMapper userMapper;

    @Autowired
    private DisscussPostMapper disscussPostMapper;

    @Autowired
    private LoginTicketMapper  loginTicketMapper;

    @Test
    public void testSelectUser() {
        User user = userMapper.selectById(101);
        System.out.println(user);
        user = userMapper.selectByName("liubei");
        System.out.println(user);
        user = userMapper.selectByEmail("nowcoder101@sina.com");
        System.out.println(user);
    }

    @Test
    public void testInsertUser() {
        User user= new User();
        user.setUsername("anlei");
        user.setEmail("nowcoderl101@sinb.com");
        user.setHeaderUrl("http://images.nowcoder.com/head/100t.png");
        user.setPassword("119916");
        user.setActivationCode("69dcd69f4c0145058df820e90820ba1e");
        user.setType(0);
        user.setCreateTime(new Date());
        int rows=userMapper.insertUser(user);
        System.out.println(rows);
        System.out.println(user.getId());

    }

    @Test
    public void updateStatus()
    {
        userMapper.updateStatus(150,1);
    }
    @Test
    public void testSelectPost() {
        List<DiscussPost> list = disscussPostMapper.selectDiscussPosts(0,0,10);
        for (DiscussPost post:list){
            System.out.println(post);
        }
        int rows = disscussPostMapper.selectDiscussPostRow(101);
        System.out.println(rows);
    }

    @Test
    public void testTicket()
    {
//        LoginTicket loginTicket = new LoginTicket();
//        loginTicket.setTicket("jkagsik");
//        loginTicket.setExpired(new Date());
//        loginTicket.setUserId(120);
//        loginTicketMapper.insertLoginTicket(loginTicket);

        LoginTicket loginTicket1=loginTicketMapper.selectbyTicket("jkagsik");
        int ss=loginTicketMapper.updatestatus("jkagsik",2);
    }

}
