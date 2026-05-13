package com.nowcode.community.service;

import com.nowcode.community.dao.AlphaDao;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Service;

@Service
//@Scope("prototype")
public class AlphaService {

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
}
