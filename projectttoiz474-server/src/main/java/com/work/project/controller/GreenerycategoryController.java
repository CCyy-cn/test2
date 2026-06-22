package com.work.project.controller;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.yulichang.wrapper.MPJLambdaWrapper;

import com.work.project.bean.User;
import com.work.project.bean.Greenerycategory;
import com.work.project.dto.GreenerycategoryDto;
import com.work.project.mapper.GreenerycategoryMapper;
import com.work.project.response.GetResponse;
import com.work.project.service.GreenerycategoryService;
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
@RequestMapping("/greenerycategory")
public class GreenerycategoryController {

    
    @Autowired
    GreenerycategoryService greenerycategoryService;
    @javax.annotation.Resource
    private GreenerycategoryMapper greenerycategoryMapper;
    
    @RequestMapping("/store")
    public RetJson createGreenerycategory(HttpServletRequest request, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

        

                String gc_remark = jsonObject.getString("gc_remark");
        String vnzgc_name = jsonObject.getString("vnzgc_name");
        Integer userid = (Integer) request.getAttribute("user_id");
        
    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String cd = now.format(formatter);

    ;
        String md = jsonObject.getString("md");


        Greenerycategory greenerycategory = new Greenerycategory();
        greenerycategory.setGc_remark(gc_remark);
        greenerycategory.setVnzgc_name(vnzgc_name);
        greenerycategory.setUserid(userid);
        greenerycategory.setCd(cd);
        greenerycategory.setMd(md);

        greenerycategoryService.save(greenerycategory);
        return new RetJson<>(0, "success", greenerycategory);
    }
    
    @RequestMapping("/destroy")
    public RetJson removeGreenerycategoryById (HttpServletRequest request, @RequestParam("id") Integer id){
        MPJLambdaWrapper<Greenerycategory> wrapper = new MPJLambdaWrapper<Greenerycategory>();
       
        
        wrapper.eq("id",id);
        boolean isDeleted = greenerycategoryService.remove(wrapper);
        return new RetJson<>(0, "success", isDeleted);
    }

    
    /**
     * 清空所有记录
     * @param request HTTP请求
     * @return 操作结果
     */
    @RequestMapping("/clear")
    public RetJson clearGreenerycategory(HttpServletRequest request) {
        try {
            MPJLambdaWrapper<Greenerycategory> wrapper = new MPJLambdaWrapper<Greenerycategory>();
       
        
            
            // 执行删除操作
            boolean isDeleted = greenerycategoryService.remove(wrapper);
            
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
    public RetJson updateGreenerycategoryById(HttpServletRequest request, @RequestParam("id") Integer id, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

                String gc_remark = jsonObject.getString("gc_remark");
        String vnzgc_name = jsonObject.getString("vnzgc_name");
        
        String cd = jsonObject.getString("cd");
        
    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String md = now.format(formatter);

    ;

        Greenerycategory greenerycategory = new Greenerycategory();
        greenerycategory.setGc_remark(gc_remark);
        greenerycategory.setVnzgc_name(vnzgc_name);
        
        greenerycategory.setCd(cd);
        greenerycategory.setMd(md);

        UpdateWrapper<Greenerycategory> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id",id);
        boolean isUpdate = greenerycategoryService.update(greenerycategory,updateWrapper);
        return new RetJson<>(0, "success", greenerycategory);
    }

    @RequestMapping("/index")
    public RetJson  getGreenerycategory(HttpServletRequest request,
        @RequestParam(name = "pg", defaultValue = "1") String pg,
        @RequestParam(name = "limit", defaultValue = "10") String limit, 
    
        @RequestParam(name = "vnzgc_name",defaultValue = "") String vnzgc_name,
        @RequestParam(name = "userid",defaultValue = "") String userid,
        @RequestParam(name = "cd",defaultValue = "") String cd,
        @RequestParam(name = "md",defaultValue = "") String md) {
        
        MPJLambdaWrapper<Greenerycategory> wrapper = new MPJLambdaWrapper<Greenerycategory>();
       
        wrapper.selectAll(Greenerycategory.class)
            .select(User::getUser_name, User::getAvatar)
            .selectAs(User::getUser_name, "username")
            .selectAs(User::getAvatar, "useravatar")
            .leftJoin(User.class, User::getId, Greenerycategory::getUserid);


        wrapper.orderByDesc(Greenerycategory::getId);

        
        if ( !vnzgc_name.isEmpty() ) wrapper.like(Greenerycategory::getVnzgc_name,vnzgc_name);
        if ( !userid.isEmpty() ) wrapper.eq(Greenerycategory::getUserid,userid);
        if ( !cd.isEmpty() ) wrapper.ge(Greenerycategory::getCd, cd);

        if ( !md.isEmpty() ) wrapper.ge(Greenerycategory::getMd, md);

        
        IPage<GreenerycategoryDto> pageParam = greenerycategoryMapper.selectJoinPage(
        new Page<GreenerycategoryDto>(Long.parseLong(pg), Long.parseLong(limit)),
        GreenerycategoryDto.class,
        wrapper);
        List<GreenerycategoryDto> records = pageParam.getRecords();//数据list集合
        long total = pageParam.getTotal();//获取总记录数
        long getCurrent = pageParam.getCurrent();
        // 分页查询 end
        GetResponse result = new GetResponse(getCurrent,  total,records);
        return new RetJson<>(0, "success", result);
    
    }

    
    @RequestMapping("/show")
    public  Greenerycategory getGreenerycategoryById(HttpServletRequest request , @RequestParam(name = "id", defaultValue = "1") String id,
        @RequestParam(name = "pg", defaultValue = "1") String pg,
        @RequestParam(name = "limit", defaultValue = "10") String limit, 
    
        @RequestParam(name = "vnzgc_name",defaultValue = "") String vnzgc_name,
        @RequestParam(name = "userid",defaultValue = "") String userid,
        @RequestParam(name = "cd",defaultValue = "") String cd,
        @RequestParam(name = "md",defaultValue = "") String md) {
         
        MPJLambdaWrapper<Greenerycategory> wrapper = new MPJLambdaWrapper<Greenerycategory>();
       
        wrapper.selectAll(Greenerycategory.class)
            .select(User::getUser_name, User::getAvatar)
            .selectAs(User::getUser_name, "username")
            .selectAs(User::getAvatar, "useravatar")
            .leftJoin(User.class, User::getId, Greenerycategory::getUserid);

        wrapper.orderByDesc(Greenerycategory::getId);
        if ( !id.isEmpty() ) wrapper.eq(Greenerycategory::getId,id);
        
        if ( !vnzgc_name.isEmpty() ) wrapper.like(Greenerycategory::getVnzgc_name,vnzgc_name);
        if ( !userid.isEmpty() ) wrapper.eq(Greenerycategory::getUserid,userid);
        if ( !cd.isEmpty() ) wrapper.ge(Greenerycategory::getCd, cd);

        if ( !md.isEmpty() ) wrapper.ge(Greenerycategory::getMd, md);


        wrapper.last("LIMIT 1");
        List< Greenerycategory> resultList = greenerycategoryMapper.selectJoinList( Greenerycategory.class, wrapper);
        
        if (resultList != null && !resultList.isEmpty()) {
            return resultList.get(0);
        } else {
           
            return null;
        }
        
    }

    
}
    
    
