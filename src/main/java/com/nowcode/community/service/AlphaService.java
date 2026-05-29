package com.nowcode.community.service;

import com.nowcode.community.dao.AlphaDao;
import com.nowcode.community.dao.DisscussPostMapper;
import com.nowcode.community.dao.UserMapper;
import com.nowcode.community.entity.DiscussPost;
import com.nowcode.community.entity.User;
import com.nowcode.community.util.CommunityUtil;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.Date;

@Service
//@Scope("prototype")
public class AlphaService {
    @Autowired

    private UserMapper userMapper;
    @Autowired
    private DisscussPostMapper disscussPostMapper;
    @Autowired
    private TransactionTemplate transactionTemplate;

    public AlphaService()
    {
        System.out.println("实例化");
    }

    @PostConstruct // 方法会在构造之后调用
    public void init(){
        System.out.println("初始化");
    }

    @PreDestroy
    public void destory()
    {
        System.out.println("销毁");

    }
    @Autowired
    private AlphaDao alphaDao;
    public String cheek() {
        return alphaDao.select();
    }

    //REQUIRED: 支持当前事务（外部事物），如果不存在则创建新事物
    //REQUIRED_NEW: 创建一个新事务，并暂停当前事务（外部事物）
    //NESTED: 如果当前存在外部事务，则嵌套在该事务中执行，否则REQUIRED

    //声明式事务
    @Transactional(isolation = Isolation.READ_COMMITTED,propagation = Propagation.REQUIRED)
    public Object save1(){
        //  新增用户
        User user = new User();
        user.setUsername("al");
        user.setStatue(0);
        user.setCreateTime(new Date());
        user.setType(0);
        user.setSalt(CommunityUtil.generateUUID().substring(0,5));
        user.setPassword(CommunityUtil.md5("123"+user.getSalt()));
        user.setEmail("alpha@qq.com");
        user.setHeaderUrl("http://images.nowcoder.com/head/24t.png");
        userMapper.insertUser(user);

        // 新增post
        DiscussPost discussPost = new DiscussPost();
        discussPost.setUserid(user.getId());
        discussPost.setTitle("xin");
        discussPost.setContent("oasdhocndosanodiniofashdnofas");
        discussPost.setCreateTime(new Date());
        disscussPostMapper.insertDiscussPostRow(discussPost);
        Integer.valueOf("abs");
        return "ok";

    }
    //编程式事务
    public Object save2(){
        transactionTemplate.setIsolationLevel(TransactionDefinition.ISOLATION_READ_COMMITTED);
        transactionTemplate.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRED);
        return transactionTemplate.execute(new TransactionCallback<Object>() {
            @Override
            public Object doInTransaction(TransactionStatus status) {
                //  新增用户
                User user = new User();
                user.setUsername("al1");
                user.setStatue(0);
                user.setCreateTime(new Date());
                user.setType(0);
                user.setSalt(CommunityUtil.generateUUID().substring(0,5));
                user.setPassword(CommunityUtil.md5("123"+user.getSalt()));
                user.setEmail("alpha@qq.com");
                user.setHeaderUrl("http://images.nowcoder.com/head/24t.png");
                userMapper.insertUser(user);

                // 新增post
                DiscussPost discussPost = new DiscussPost();
                discussPost.setUserid(user.getId());
                discussPost.setTitle("xin1");
                discussPost.setContent("oasdhocndosanodiniofashdnofas");
                discussPost.setCreateTime(new Date());
                disscussPostMapper.insertDiscussPostRow(discussPost);

                Integer.valueOf("abs");
                return "ok";
            }
        });


    }

}
