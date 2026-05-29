package com.nowcode.community.service;

import com.nowcode.community.dao.DisscussPostMapper;
import com.nowcode.community.entity.DiscussPost;
import com.nowcode.community.util.SensitiveFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.util.HtmlUtils;

import java.util.List;

@Service

public class DiscussPostService {
    @Autowired
    private DisscussPostMapper disscussPostMapper;

    @Autowired
    private SensitiveFilter sensitiveFilter;

    public List<DiscussPost> findDiscussPosts(int userId, int offset, int limit)
    {
        return disscussPostMapper.selectDiscussPosts(userId,offset,limit);
    }

    public int findDiscussPostRows(int userId){
        return disscussPostMapper.selectDiscussPostRow(userId);
    }

    public int addDiscussPost(DiscussPost discussPost){

        if (discussPost == null){
            throw new IllegalArgumentException("参数不能为空");
        }
        //转义HTML标记
        discussPost.setTitle(HtmlUtils.htmlEscape(discussPost.getTitle()));
        discussPost.setContent(HtmlUtils.htmlEscape(discussPost.getContent()));
        //过滤敏感词
        discussPost.setTitle(sensitiveFilter.filter(discussPost.getTitle()));
        discussPost.setContent(sensitiveFilter.filter(discussPost.getContent()));
        return  disscussPostMapper.insertDiscussPostRow(discussPost);}

    //查看对应帖子的详情页面
    public DiscussPost findDiscussPostById(int id){
        return disscussPostMapper.selectDiscussPostById(id);
    }

    //更新帖子评论数量
    public int updateCommentCount(int id,int commentCount){
        return disscussPostMapper.updateCommentCount(id,commentCount);
    }

}
