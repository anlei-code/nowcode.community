package com.nowcode.community.service;

import com.nowcode.community.dao.DisscussPostMapper;
import com.nowcode.community.entity.DiscussPost;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service

public class DiscussPostService {
    @Autowired
    private DisscussPostMapper disscussPostMapper;

    public List<DiscussPost> findDiscussPosts(int userId, int offset, int limit)
    {
        return disscussPostMapper.selectDiscussPosts(userId,offset,limit);
    }

    public int findDiscussPostRows(int userId){
        return disscussPostMapper.selectDiscussPostRow(userId);
    }

}
