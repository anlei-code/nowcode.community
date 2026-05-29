package com.nowcode.community.control;

import com.nowcode.community.dao.DisscussPostMapper;
import com.nowcode.community.entity.Comment;
import com.nowcode.community.entity.DiscussPost;
import com.nowcode.community.entity.Page;
import com.nowcode.community.entity.User;
import com.nowcode.community.service.CommentService;
import com.nowcode.community.service.DiscussPostService;
import com.nowcode.community.service.UserService;
import com.nowcode.community.util.CommunityConstant;
import com.nowcode.community.util.CommunityUtil;
import com.nowcode.community.util.HostHolder;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.*;

@Controller
@RequestMapping(path = "/discuss")
public class DiscussPostController implements CommunityConstant {
    @Autowired
    private DiscussPostService discussPostService;

    @Autowired
    private HostHolder hostHolder;

    @Autowired
    private UserService userService;

    @Autowired
    private CommentService commentService;

    @RequestMapping(path = "/add", method = RequestMethod.POST)
    @ResponseBody
    public String addDiscussPost(String title, String content) {
        User user = hostHolder.getUser();
        if (user == null){
            return CommunityUtil.getJSONString(403,"你还没有登录");
        }
        DiscussPost discussPost = new DiscussPost();
        discussPost.setUserid(user.getId());
        discussPost.setTitle(title);
        discussPost.setContent(content);
        discussPost.setScore(0);
        discussPost.setStatus(0);
        discussPost.setCommentCount(0);
        discussPost.setCreateTime(new Date());
        discussPostService.addDiscussPost(discussPost);
        //报错的情况将来统一处理
        return CommunityUtil.getJSONString(0,"发布成功");
    }

    @RequestMapping(path ="/detail/{discussPostId}",method = RequestMethod.GET)
    public String getDiscussPost(@PathVariable("discussPostId") int id, Model model, Page page){
        //帖子
        DiscussPost discussPost = discussPostService.findDiscussPostById(id);
        model.addAttribute("discussPost",discussPost);
        //作者
        User user = userService.findUserById(discussPost.getUserid());
        model.addAttribute("user",user);

        //评论的分页信息
        page.setLimit(5);
        page.setPath("/discuss/detail/" + id);
        page.setRows(discussPost.getCommentCount());

        //评论：给当前帖子的评论
        //回复：给评论的回复
        //评论列表
        List<Comment> commentList = commentService.
               findComentsByEntity( ENTITY_TYPE_POST,discussPost.getId(),page.getOffset(),page.getLimit());
        //评论VO列表
        List<Map<String,Object>> commentVolist = new ArrayList<>();

           if(commentList != null)
           {
               for(Comment comment :commentList){
                   //一个评论VO列表
                   Map<String,Object> commentVo = new HashMap<>();
                   commentVo.put("comment",comment);
                   commentVo.put("user",userService.findUserById(comment.getUserId()));

                   //回复列表
                   List<Comment> replyList = commentService.findComentsByEntity(ENTITY_TYPE_COMMENT,comment.getId(),0,Integer.MAX_VALUE);
                   //回复VO列表
                   List<Map<String,Object>> replyVoList = new ArrayList<>();
                   if (replyList != null){
                       for(Comment reply: replyList){
                           Map<String,Object> replyVo = new HashMap<>();
                           // 回复
                           replyVo.put("reply",reply);
                           //作者
                           replyVo.put("user",userService.findUserById(reply.getUserId()));
                           // 回复的目标
                           User target = reply.getTargetId() == 0 ? null : userService.findUserById(reply.getTargetId());
                           replyVo.put("target",target);
                           replyVoList.add(replyVo);
                       }
                   }

                   commentVo.put("replys",replyVoList);
                   //回复数量
                   int replyCount =  commentService.findCommentsCount(ENTITY_TYPE_COMMENT,comment.getId());
                   commentVo.put("replyCount",replyCount);
                   commentVolist.add(commentVo);
                   
               }
           }
        model.addAttribute("comments",commentVolist);
        return  "/site/discuss-detail";
    }
}
