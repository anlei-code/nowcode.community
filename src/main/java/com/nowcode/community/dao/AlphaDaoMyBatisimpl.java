package com.nowcode.community.dao;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

@Repository
@Primary
public class AlphaDaoMyBatisimpl implements AlphaDao{
    @Override
    public String select() {
        return "mybatis";
    }
}
