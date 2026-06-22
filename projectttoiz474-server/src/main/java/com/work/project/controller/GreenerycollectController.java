package com.work.project.controller;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import com.work.project.bean.Greenery;
import com.work.project.bean.User;
import com.work.project.bean.Greenerycollect;
import com.work.project.dto.GreenerycollectDto;
import com.work.project.mapper.GreenerycollectMapper;
import com.work.project.response.GetResponse;
import com.work.project.service.GreenerycollectService;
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
@RequestMapping("/greenerycollect")
public class GreenerycollectController {

    
    @Autowired
    GreenerycollectService greenerycollectService;
    @javax.annotation.Resource
    private GreenerycollectMapper greenerycollectMapper;
    
    @RequestMapping("/store")
    public RetJson createGreenerycollect(HttpServletRequest request, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

        

                Integer gcl_greeneryid = jsonObject.getInteger("gcl_greeneryid");
        Integer userid = (Integer) request.getAttribute("user_id");
        
    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String cd = now.format(formatter);

    ;
        String md = jsonObject.getString("md");


        Greenerycollect greenerycollect = new Greenerycollect();
        greenerycollect.setGcl_greeneryid(gcl_greeneryid);
        greenerycollect.setUserid(userid);
        greenerycollect.setCd(cd);
        greenerycollect.setMd(md);

        greenerycollectService.save(greenerycollect);
        return new RetJson<>(0, "success", greenerycollect);
    }
    
    @RequestMapping("/destroy")
    public RetJson removeGreenerycollectById (HttpServletRequest request, @RequestParam("id") Integer id){
        MPJLambdaWrapper<Greenerycollect> wrapper = new MPJLambdaWrapper<Greenerycollect>();
       
        
        wrapper.eq("id",id);
        boolean isDeleted = greenerycollectService.remove(wrapper);
        return new RetJson<>(0, "success", isDeleted);
    }

    
    /**
     * 清空所有记录
     * @param request HTTP请求
     * @return 操作结果
     */
    @RequestMapping("/clear")
    public RetJson clearGreenerycollect(HttpServletRequest request) {
        try {
            MPJLambdaWrapper<Greenerycollect> wrapper = new MPJLambdaWrapper<Greenerycollect>();
       
        
            
            // 执行删除操作
            boolean isDeleted = greenerycollectService.remove(wrapper);
            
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
    public RetJson updateGreenerycollectById(HttpServletRequest request, @RequestParam("id") Integer id, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

                Integer gcl_greeneryid = jsonObject.getInteger("gcl_greeneryid");
        
        String cd = jsonObject.getString("cd");
        
    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String md = now.format(formatter);

    ;

        Greenerycollect greenerycollect = new Greenerycollect();
        greenerycollect.setGcl_greeneryid(gcl_greeneryid);
        
        greenerycollect.setCd(cd);
        greenerycollect.setMd(md);

        UpdateWrapper<Greenerycollect> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id",id);
        boolean isUpdate = greenerycollectService.update(greenerycollect,updateWrapper);
        return new RetJson<>(0, "success", greenerycollect);
    }

    @RequestMapping("/index")
    public RetJson  getGreenerycollect(HttpServletRequest request,
        @RequestParam(name = "pg", defaultValue = "1") String pg,
        @RequestParam(name = "limit", defaultValue = "10") String limit, 
    
        @RequestParam(name = "gcl_greeneryid",defaultValue = "") String gcl_greeneryid,
        @RequestParam(name = "userid",defaultValue = "") String userid,
        @RequestParam(name = "cd",defaultValue = "") String cd,
        @RequestParam(name = "md",defaultValue = "") String md) {
        
        MPJLambdaWrapper<Greenerycollect> wrapper = new MPJLambdaWrapper<Greenerycollect>();
       
        
        wrapper.selectAll(Greenerycollect.class)
            .select(Greenery::getSmpgr_name)
            .leftJoin(Greenery.class, Greenery::getId, Greenerycollect::getGcl_greeneryid)
            .select(User::getUser_name, User::getAvatar)
            .selectAs(User::getUser_name, "username")
            .selectAs(User::getAvatar, "useravatar")
            .leftJoin(User.class, User::getId, Greenerycollect::getUserid);


        wrapper.orderByDesc(Greenerycollect::getId);

        
        if ( !gcl_greeneryid.isEmpty() ) wrapper.eq(Greenerycollect::getGcl_greeneryid,gcl_greeneryid); 
        if ( !userid.isEmpty() ) wrapper.eq(Greenerycollect::getUserid,userid);
        if ( !cd.isEmpty() ) wrapper.ge(Greenerycollect::getCd, cd);

        if ( !md.isEmpty() ) wrapper.ge(Greenerycollect::getMd, md);

        
        IPage<GreenerycollectDto> pageParam = greenerycollectMapper.selectJoinPage(
        new Page<GreenerycollectDto>(Long.parseLong(pg), Long.parseLong(limit)),
        GreenerycollectDto.class,
        wrapper);
        List<GreenerycollectDto> records = pageParam.getRecords();//数据list集合
        long total = pageParam.getTotal();//获取总记录数
        long getCurrent = pageParam.getCurrent();
        // 分页查询 end
        GetResponse result = new GetResponse(getCurrent,  total,records);
        return new RetJson<>(0, "success", result);
    
    }

    
    @RequestMapping("/show")
    public  GreenerycollectDto getGreenerycollectById(HttpServletRequest request , @RequestParam(name = "id", defaultValue = "1") String id,
        @RequestParam(name = "pg", defaultValue = "1") String pg,
        @RequestParam(name = "limit", defaultValue = "10") String limit, 
    
        @RequestParam(name = "gcl_greeneryid",defaultValue = "") String gcl_greeneryid,
        @RequestParam(name = "userid",defaultValue = "") String userid,
        @RequestParam(name = "cd",defaultValue = "") String cd,
        @RequestParam(name = "md",defaultValue = "") String md) {
         
        MPJLambdaWrapper<Greenerycollect> wrapper = new MPJLambdaWrapper<Greenerycollect>();
       
        
        wrapper.selectAll(Greenerycollect.class)
            .select(Greenery::getSmpgr_name)
            .leftJoin(Greenery.class, Greenery::getId, Greenerycollect::getGcl_greeneryid)
            .select(User::getUser_name, User::getAvatar)
            .selectAs(User::getUser_name, "username")
            .selectAs(User::getAvatar, "useravatar")
            .leftJoin(User.class, User::getId, Greenerycollect::getUserid);

        wrapper.orderByDesc(Greenerycollect::getId);
        if ( !id.isEmpty() ) wrapper.eq(Greenerycollect::getId,id);
        
        if ( !gcl_greeneryid.isEmpty() ) wrapper.eq(Greenerycollect::getGcl_greeneryid,gcl_greeneryid); 
        if ( !userid.isEmpty() ) wrapper.eq(Greenerycollect::getUserid,userid);
        if ( !cd.isEmpty() ) wrapper.ge(Greenerycollect::getCd, cd);

        if ( !md.isEmpty() ) wrapper.ge(Greenerycollect::getMd, md);


        wrapper.last("LIMIT 1");
        List< GreenerycollectDto> resultList = greenerycollectMapper.selectJoinList( GreenerycollectDto.class, wrapper);
        
        if (resultList != null && !resultList.isEmpty()) {
            return resultList.get(0);
        } else {
           
            return null;
        }
        
    }

    
}
    
    