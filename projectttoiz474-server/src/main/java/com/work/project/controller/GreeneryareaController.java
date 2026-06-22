package com.work.project.controller;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.yulichang.wrapper.MPJLambdaWrapper;

import com.work.project.bean.User;
import com.work.project.bean.Greeneryarea;
import com.work.project.dto.GreeneryareaDto;
import com.work.project.mapper.GreeneryareaMapper;
import com.work.project.response.GetResponse;
import com.work.project.service.GreeneryareaService;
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
@RequestMapping("/greeneryarea")
public class GreeneryareaController {

    
    @Autowired
    GreeneryareaService greeneryareaService;
    @javax.annotation.Resource
    private GreeneryareaMapper greeneryareaMapper;
    
    @RequestMapping("/store")
    public RetJson createGreeneryarea(HttpServletRequest request, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

        

                String ga_name = jsonObject.getString("ga_name");
        String ga_location = jsonObject.getString("ga_location");
        String ga_remark = jsonObject.getString("ga_remark");
        Integer userid = (Integer) request.getAttribute("user_id");
        
    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String cd = now.format(formatter);

    ;
        String md = jsonObject.getString("md");


        Greeneryarea greeneryarea = new Greeneryarea();
        greeneryarea.setGa_name(ga_name);
        greeneryarea.setGa_location(ga_location);
        greeneryarea.setGa_remark(ga_remark);
        greeneryarea.setUserid(userid);
        greeneryarea.setCd(cd);
        greeneryarea.setMd(md);

        greeneryareaService.save(greeneryarea);
        return new RetJson<>(0, "success", greeneryarea);
    }
    
    @RequestMapping("/destroy")
    public RetJson removeGreeneryareaById (HttpServletRequest request, @RequestParam("id") Integer id){
        MPJLambdaWrapper<Greeneryarea> wrapper = new MPJLambdaWrapper<Greeneryarea>();
       
        
        wrapper.eq("id",id);
        boolean isDeleted = greeneryareaService.remove(wrapper);
        return new RetJson<>(0, "success", isDeleted);
    }

    
    /**
     * 清空所有记录
     * @param request HTTP请求
     * @return 操作结果
     */
    @RequestMapping("/clear")
    public RetJson clearGreeneryarea(HttpServletRequest request) {
        try {
            MPJLambdaWrapper<Greeneryarea> wrapper = new MPJLambdaWrapper<Greeneryarea>();
       
        
            
            // 执行删除操作
            boolean isDeleted = greeneryareaService.remove(wrapper);
            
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
    public RetJson updateGreeneryareaById(HttpServletRequest request, @RequestParam("id") Integer id, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

                String ga_name = jsonObject.getString("ga_name");
        String ga_location = jsonObject.getString("ga_location");
        String ga_remark = jsonObject.getString("ga_remark");
        
        String cd = jsonObject.getString("cd");
        
    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String md = now.format(formatter);

    ;

        Greeneryarea greeneryarea = new Greeneryarea();
        greeneryarea.setGa_name(ga_name);
        greeneryarea.setGa_location(ga_location);
        greeneryarea.setGa_remark(ga_remark);
        
        greeneryarea.setCd(cd);
        greeneryarea.setMd(md);

        UpdateWrapper<Greeneryarea> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id",id);
        boolean isUpdate = greeneryareaService.update(greeneryarea,updateWrapper);
        return new RetJson<>(0, "success", greeneryarea);
    }

    @RequestMapping("/index")
    public RetJson  getGreeneryarea(HttpServletRequest request,
        @RequestParam(name = "pg", defaultValue = "1") String pg,
        @RequestParam(name = "limit", defaultValue = "10") String limit, 
    
        @RequestParam(name = "ga_name",defaultValue = "") String ga_name,
        @RequestParam(name = "ga_location",defaultValue = "") String ga_location,
        @RequestParam(name = "userid",defaultValue = "") String userid,
        @RequestParam(name = "cd",defaultValue = "") String cd,
        @RequestParam(name = "md",defaultValue = "") String md) {
        
        MPJLambdaWrapper<Greeneryarea> wrapper = new MPJLambdaWrapper<Greeneryarea>();
       
        wrapper.selectAll(Greeneryarea.class)
            .select(User::getUser_name, User::getAvatar)
            .selectAs(User::getUser_name, "username")
            .selectAs(User::getAvatar, "useravatar")
            .leftJoin(User.class, User::getId, Greeneryarea::getUserid);


        wrapper.orderByDesc(Greeneryarea::getId);

        
        if ( !ga_name.isEmpty() ) wrapper.like(Greeneryarea::getGa_name,ga_name);
        if ( !ga_location.isEmpty() ) wrapper.like(Greeneryarea::getGa_location,ga_location);
        if ( !userid.isEmpty() ) wrapper.eq(Greeneryarea::getUserid,userid);
        if ( !cd.isEmpty() ) wrapper.ge(Greeneryarea::getCd, cd);

        if ( !md.isEmpty() ) wrapper.ge(Greeneryarea::getMd, md);

        
        IPage<GreeneryareaDto> pageParam = greeneryareaMapper.selectJoinPage(
        new Page<GreeneryareaDto>(Long.parseLong(pg), Long.parseLong(limit)),
        GreeneryareaDto.class,
        wrapper);
        List<GreeneryareaDto> records = pageParam.getRecords();//数据list集合
        long total = pageParam.getTotal();//获取总记录数
        long getCurrent = pageParam.getCurrent();
        // 分页查询 end
        GetResponse result = new GetResponse(getCurrent,  total,records);
        return new RetJson<>(0, "success", result);
    
    }

    
    @RequestMapping("/show")
    public  Greeneryarea getGreeneryareaById(HttpServletRequest request , @RequestParam(name = "id", defaultValue = "1") String id,
        @RequestParam(name = "pg", defaultValue = "1") String pg,
        @RequestParam(name = "limit", defaultValue = "10") String limit, 
    
        @RequestParam(name = "ga_name",defaultValue = "") String ga_name,
        @RequestParam(name = "ga_location",defaultValue = "") String ga_location,
        @RequestParam(name = "userid",defaultValue = "") String userid,
        @RequestParam(name = "cd",defaultValue = "") String cd,
        @RequestParam(name = "md",defaultValue = "") String md) {
         
        MPJLambdaWrapper<Greeneryarea> wrapper = new MPJLambdaWrapper<Greeneryarea>();
       
        wrapper.selectAll(Greeneryarea.class)
            .select(User::getUser_name, User::getAvatar)
            .selectAs(User::getUser_name, "username")
            .selectAs(User::getAvatar, "useravatar")
            .leftJoin(User.class, User::getId, Greeneryarea::getUserid);

        wrapper.orderByDesc(Greeneryarea::getId);
        if ( !id.isEmpty() ) wrapper.eq(Greeneryarea::getId,id);
        
        if ( !ga_name.isEmpty() ) wrapper.like(Greeneryarea::getGa_name,ga_name);
        if ( !ga_location.isEmpty() ) wrapper.like(Greeneryarea::getGa_location,ga_location);
        if ( !userid.isEmpty() ) wrapper.eq(Greeneryarea::getUserid,userid);
        if ( !cd.isEmpty() ) wrapper.ge(Greeneryarea::getCd, cd);

        if ( !md.isEmpty() ) wrapper.ge(Greeneryarea::getMd, md);


        wrapper.last("LIMIT 1");
        List< Greeneryarea> resultList = greeneryareaMapper.selectJoinList( Greeneryarea.class, wrapper);
        
        if (resultList != null && !resultList.isEmpty()) {
            return resultList.get(0);
        } else {
           
            return null;
        }
        
    }

    
}
    
    
