package com.work.project.controller;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import com.work.project.bean.Post;
import com.work.project.bean.User;
import com.work.project.bean.Postcomment;
import com.work.project.dto.PostcommentDto;
import com.work.project.mapper.PostcommentMapper;
import com.work.project.response.GetResponse;
import com.work.project.service.PostcommentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.work.project.response.RetJson;

import javax.servlet.http.HttpServletRequest;
import java.util.Date;
import java.util.List;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;



//@ResponseBody /* 此注解表示该类下的所有方法返回的数据都是直接写给浏览器的，而不是跳转页面 */
//@Controller
// 快速日志打印
@Slf4j
@RestController /* == @ResponseBody 和 @Controller */
@RequestMapping("/postcomment")
public class PostcommentController {

    
    @Autowired
    PostcommentService postcommentService;
    @javax.annotation.Resource
    private PostcommentMapper postcommentMapper;
    
    @RequestMapping("/store")
    public RetJson createPostcomment(HttpServletRequest request, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

        

                Integer pco_postid = jsonObject.getInteger("pco_postid");
        String pco_content = jsonObject.getString("pco_content");
        Integer pco_status = jsonObject.getInteger("pco_status");
        Integer userid = (Integer) request.getAttribute("user_id");
        
    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String cd = now.format(formatter);

    ;
        String md = jsonObject.getString("md");


        Postcomment postcomment = new Postcomment();
        postcomment.setPco_postid(pco_postid);
        postcomment.setPco_content(pco_content);
        postcomment.setPco_status(pco_status);
        postcomment.setUserid(userid);
        postcomment.setCd(cd);
        postcomment.setMd(md);

        postcommentService.save(postcomment);
        return new RetJson<>(0, "success", postcomment);
    }
    
    @RequestMapping("/destroy")
    public RetJson removePostcommentById (HttpServletRequest request, @RequestParam("id") Integer id){
        MPJLambdaWrapper<Postcomment> wrapper = new MPJLambdaWrapper<Postcomment>();
       
        
        wrapper.eq("id",id);
        boolean isDeleted = postcommentService.remove(wrapper);
        return new RetJson<>(0, "success", isDeleted);
    }

    
    /**
     * 清空所有记录
     * @param request HTTP请求
     * @return 操作结果
     */
    @RequestMapping("/clear")
    public RetJson clearPostcomment(HttpServletRequest request) {
        try {
            MPJLambdaWrapper<Postcomment> wrapper = new MPJLambdaWrapper<Postcomment>();
       
        
            
            // 执行删除操作
            boolean isDeleted = postcommentService.remove(wrapper);
            
            if (isDeleted) {
                return new RetJson<>(0, "成功清空所有记录", null);
            } else {
                return new RetJson<>(1, "清空记录失败", null);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return new RetJson<>(1, "清空记录时发生错误: " + e.getMessage(), null);
        }
    }

    @RequestMapping("/update")
    public RetJson updatePostcommentById(HttpServletRequest request, @RequestParam("id") Integer id, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

                Integer pco_postid = jsonObject.getInteger("pco_postid");
        String pco_content = jsonObject.getString("pco_content");
        Integer pco_status = jsonObject.getInteger("pco_status");
        
        String cd = jsonObject.getString("cd");
        
    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String md = now.format(formatter);

    ;

        Postcomment postcomment = new Postcomment();
        postcomment.setPco_postid(pco_postid);
        postcomment.setPco_content(pco_content);
        postcomment.setPco_status(pco_status);
        
        postcomment.setCd(cd);
        postcomment.setMd(md);

        UpdateWrapper<Postcomment> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id",id);
        boolean isUpdate = postcommentService.update(postcomment,updateWrapper);
        return new RetJson<>(0, "success", postcomment);
    }

    @RequestMapping("/index")
    public RetJson  getPostcomment(HttpServletRequest request,
        @RequestParam(name = "pg", defaultValue = "1") String pg,
        @RequestParam(name = "limit", defaultValue = "10") String limit, 
    
        @RequestParam(name = "pco_postid",defaultValue = "") String pco_postid,
        @RequestParam(name = "pco_status",defaultValue = "") String pco_status,
        @RequestParam(name = "userid",defaultValue = "") String userid,
        @RequestParam(name = "cd",defaultValue = "") String cd,
        @RequestParam(name = "md",defaultValue = "") String md) {
        
        MPJLambdaWrapper<Postcomment> wrapper = new MPJLambdaWrapper<Postcomment>();
       
        
        wrapper.selectAll(Postcomment.class)
            .select(Post::getJiipo_title)
            .leftJoin(Post.class, Post::getId, Postcomment::getPco_postid)
            .select(User::getUser_name, User::getAvatar)
            .selectAs(User::getUser_name, "username")
            .selectAs(User::getAvatar, "useravatar")
            .leftJoin(User.class, User::getId, Postcomment::getUserid);


        wrapper.orderByDesc(Postcomment::getId);

        
        if ( !pco_postid.isEmpty() ) wrapper.eq(Postcomment::getPco_postid,pco_postid); 
        if ( !pco_status.isEmpty() ) wrapper.eq(Postcomment::getPco_status,pco_status); 
        if ( !userid.isEmpty() ) wrapper.eq(Postcomment::getUserid,userid);
        if ( !cd.isEmpty() ) wrapper.ge(Postcomment::getCd, cd);

        if ( !md.isEmpty() ) wrapper.ge(Postcomment::getMd, md);

        
        IPage<PostcommentDto> pageParam = postcommentMapper.selectJoinPage(
        new Page<PostcommentDto>(Long.parseLong(pg), Long.parseLong(limit)),
        PostcommentDto.class,
        wrapper);
        List<PostcommentDto> records = pageParam.getRecords();//数据list集合
        long total = pageParam.getTotal();//获取总记录数
        long getCurrent = pageParam.getCurrent();
        // 分页查询 end
        GetResponse result = new GetResponse(getCurrent,  total,records);
        return new RetJson<>(0, "success", result);
    
    }

    
    @RequestMapping("/show")
    public  PostcommentDto getPostcommentById(HttpServletRequest request , @RequestParam(name = "id", defaultValue = "1") String id,
        @RequestParam(name = "pg", defaultValue = "1") String pg,
        @RequestParam(name = "limit", defaultValue = "10") String limit, 
    
        @RequestParam(name = "pco_postid",defaultValue = "") String pco_postid,
        @RequestParam(name = "pco_status",defaultValue = "") String pco_status,
        @RequestParam(name = "userid",defaultValue = "") String userid,
        @RequestParam(name = "cd",defaultValue = "") String cd,
        @RequestParam(name = "md",defaultValue = "") String md) {
         
        MPJLambdaWrapper<Postcomment> wrapper = new MPJLambdaWrapper<Postcomment>();
       
        
        wrapper.selectAll(Postcomment.class)
            .select(Post::getJiipo_title)
            .leftJoin(Post.class, Post::getId, Postcomment::getPco_postid)
            .select(User::getUser_name, User::getAvatar)
            .selectAs(User::getUser_name, "username")
            .selectAs(User::getAvatar, "useravatar")
            .leftJoin(User.class, User::getId, Postcomment::getUserid);

        wrapper.orderByDesc(Postcomment::getId);
        if ( !id.isEmpty() ) wrapper.eq(Postcomment::getId,id);
        
        if ( !pco_postid.isEmpty() ) wrapper.eq(Postcomment::getPco_postid,pco_postid); 
        if ( !pco_status.isEmpty() ) wrapper.eq(Postcomment::getPco_status,pco_status); 
        if ( !userid.isEmpty() ) wrapper.eq(Postcomment::getUserid,userid);
        if ( !cd.isEmpty() ) wrapper.ge(Postcomment::getCd, cd);

        if ( !md.isEmpty() ) wrapper.ge(Postcomment::getMd, md);


        wrapper.last("LIMIT 1");
        List< PostcommentDto> resultList = postcommentMapper.selectJoinList( PostcommentDto.class, wrapper);
        
        if (resultList != null && !resultList.isEmpty()) {
            return resultList.get(0);
        } else {
           
            return null;
        }
        
    }

    
}
    
    