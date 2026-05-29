package com.nowcode.community.service;

import com.nowcode.community.dao.LoginTicketMapper;
import com.nowcode.community.dao.UserMapper;
import com.nowcode.community.entity.LoginTicket;
import com.nowcode.community.entity.User;
import com.nowcode.community.util.CommunityConstant;
import com.nowcode.community.util.CommunityUtil;
import com.nowcode.community.util.MailClient;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@Service
public class UserService implements CommunityConstant {
    private static final Logger log = LoggerFactory.getLogger(UserService.class);
    @Autowired
    private UserMapper userMapper;

    @Autowired
    private MailClient mailClient;

    @Autowired
    private TemplateEngine templateEngine;

    @Autowired
    private LoginTicketMapper loginTicketMapper;

    @Value("${community.path.domain}")
    private String domain;

    @Value("${server.servlet.context-path}")
    private String contextPath;

    public User findUserById(int id) {
        return userMapper.selectById(id);
    }

    public Map<String,Object> register(User user){

        Map<String,Object> map =new HashMap<>();
        //空值处理
        if(user == null)
        { throw new IllegalArgumentException("参数不能为空");}

        if(StringUtils.isBlank(user.getUsername()))
        { map.put("usernameMsg","账号不能为空！");
            return map;
        }

        if(StringUtils.isBlank(user.getPassword()))
        { map.put("passwordMsg","密码不能为空！");
            return map;
        }

        if(StringUtils.isBlank(user.getEmail()))
        { map.put("emailMsg","邮箱不能为空！");
            return map;
        }
        //验证账号
        User u = userMapper.selectByName(user.getUsername());
        if (u!=null)
        {
            map.put("usernameMsg","该账号已存在！");
            return map;
        }

        //验证邮箱
        u = userMapper.selectByEmail(user.getEmail());
        if (u!=null)
        {
            map.put("emailMsg","邮箱已经注册过！");
            return map;
        }

        // 注册用户
        user.setSalt(CommunityUtil.generateUUID().substring(0,5));
        user.setPassword(CommunityUtil.md5(user.getPassword()+user.getSalt()));
        user.setType(0);
        user.setStatue(0);
        user.setActivationCode(CommunityUtil.generateUUID());
        user.setHeaderUrl(String.format("http://images.nowcoder.com/head/%dt.png",new Random().nextInt(1000)));
        user.setCreateTime(new Date());
        userMapper.insertUser(user);

        // 发送激活邮件
        Context context = new Context();
        context.setVariable("email",user.getEmail());

        // http://localhost:8080/community/activation/101/code
        String url= domain+contextPath + "/activation/" + user.getId()+ "/" + user.getActivationCode();
        context.setVariable("url",url);

        String content=templateEngine.process("/mail/activation",context);
        mailClient.sendMail(user.getEmail(), "激活账号", content);
        return  map;
    }

    public int activation(int userId,String code){

        User user= userMapper.selectById(userId);
        if (user.getStatue()==1)
        {
            return ACTIVATION_REPEAT;
        }
        else if (user.getActivationCode().equals(code))
        {
            userMapper.updateStatus(userId,1);
            return ACTIVATION_SUCCESS;
        }
        else{
            return ACTIVATION_FAILURE;
        }


    }

    public Map<String,Object>login(String username,String password,int expiredSeconds){
        Map<String,Object> map = new HashMap<>();
        //判断空值
        if(StringUtils.isBlank(username)){
            map.put("usernameMsg","用户名不能为空!");
            return map;
        }

        if(StringUtils.isBlank(password)){
            map.put("passwordMsg","密码不能为空!");
            return map;
        }

        User user = userMapper.selectByName(username);
        if (user==null){
            map.put("usernameMsg","用户不存在!");
            return  map;
        }

        if (user.getStatue()==0){
            map.put("usernameMsg","该账号未激活！");
            return map;
        }
        String passwordmd5= CommunityUtil.md5(password + user.getSalt());

        if (!passwordmd5.equals(user.getPassword())){
            map.put("passwordMsg","密码错误！");
            return map;
        }

        // 生成登录凭证,并插入
        LoginTicket loginTicket = new LoginTicket();
        loginTicket.setUserId(user.getId());
        loginTicket.setTicket(CommunityUtil.generateUUID());
        loginTicket.setStatus(0);
        loginTicket.setExpired(new Date(System.currentTimeMillis() + expiredSeconds * 1000));
        loginTicketMapper.insertLoginTicket(loginTicket);
        map.put("ticket",loginTicket.getTicket());
        return map;
    }

    public void logout(String ticket){
        loginTicketMapper.updatestatus(ticket,1);
    }

    public LoginTicket findLoginTicket(String ticket){
        return loginTicketMapper.selectbyTicket(ticket);
    }

    public int updateHeader(int userId,String headerUrl){
        return userMapper.updateHeader(userId,headerUrl);
    }

    public Map<String,Object> updatePassword(int userId, String oldPassword, String newPassword, String confirmPassword){
        Map<String,Object> map = new HashMap<>();

        if(StringUtils.isBlank(oldPassword)){
            map.put("oldPasswordMsg","请输入原密码！");
            return map;
        }
        if(StringUtils.isBlank(newPassword)){
            map.put("newPasswordMsg","请输入新密码！");
            return map;
        }
        if(StringUtils.isBlank(confirmPassword)){
            map.put("confirmPasswordMsg","请再次输入新密码！");
            return map;
        }
        if(!newPassword.equals(confirmPassword)){
            map.put("confirmPasswordMsg","两次输入的密码不一致！");
            return map;
        }

        User user = userMapper.selectById(userId);
        String oldPasswordMd5 = CommunityUtil.md5(oldPassword + user.getSalt());
        if(!oldPasswordMd5.equals(user.getPassword())){
            map.put("oldPasswordMsg","原密码错误！");
            return map;
        }

        String newPasswordMd5 = CommunityUtil.md5(newPassword + user.getSalt());
        userMapper.updatePassword(userId, newPasswordMd5);
        return map;
    }

}
