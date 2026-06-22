package com.work.project.controller;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import com.work.project.bean.Greenery;
import com.work.project.bean.User;
import com.work.project.bean.Greenerycomment;
import com.work.project.dto.GreenerycommentDto;
import com.work.project.mapper.GreenerycommentMapper;
import com.work.project.mapper.GreenerymanagerMapper;
import com.work.project.mapper.MaintenanceplanMapper;
import com.work.project.response.GetResponse;
import com.work.project.service.GreenerycommentService;
import com.work.project.util.GreeneryManagerScopeUtil;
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
@RequestMapping("/greenerycomment")
public class GreenerycommentController {

    
    @Autowired
    GreenerycommentService greenerycommentService;
    @javax.annotation.Resource
    private GreenerycommentMapper greenerycommentMapper;
    @javax.annotation.Resource
    private GreenerymanagerMapper greenerymanagerMapper;
    @javax.annotation.Resource
    private MaintenanceplanMapper maintenanceplanMapper;
    
    @RequestMapping("/store")
    public RetJson createGreenerycomment(HttpServletRequest request, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

        

                Integer gco_greeneryid = jsonObject.getInteger("gco_greeneryid");
        String gco_content = jsonObject.getString("gco_content");
        Integer gco_status = jsonObject.getInteger("gco_status");
        Integer userid = (Integer) request.getAttribute("user_id");
        
    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String cd = now.format(formatter);

    ;
        String md = jsonObject.getString("md");


        Greenerycomment greenerycomment = new Greenerycomment();
        greenerycomment.setGco_greeneryid(gco_greeneryid);
        greenerycomment.setGco_content(gco_content);
        greenerycomment.setGco_status(gco_status);
        greenerycomment.setUserid(userid);
        greenerycomment.setCd(cd);
        greenerycomment.setMd(md);

        greenerycommentService.save(greenerycomment);
        return new RetJson<>(0, "success", greenerycomment);
    }
    
    @RequestMapping("/destroy")
    public RetJson removeGreenerycommentById (HttpServletRequest request, @RequestParam("id") Integer id){
        MPJLambdaWrapper<Greenerycomment> wrapper = new MPJLambdaWrapper<Greenerycomment>();
       
        
        wrapper.eq("id",id);
        boolean isDeleted = greenerycommentService.remove(wrapper);
        return new RetJson<>(0, "success", isDeleted);
    }

    
    /**
     * 清空所有记录
     * @param request HTTP请求
     * @return 操作结果
     */
    @RequestMapping("/clear")
    public RetJson clearGreenerycomment(HttpServletRequest request) {
        try {
            MPJLambdaWrapper<Greenerycomment> wrapper = new MPJLambdaWrapper<Greenerycomment>();
       
        
            
            // 执行删除操作
            boolean isDeleted = greenerycommentService.remove(wrapper);
            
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
    public RetJson updateGreenerycommentById(HttpServletRequest request, @RequestParam("id") Integer id, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

                Integer gco_greeneryid = jsonObject.getInteger("gco_greeneryid");
        String gco_content = jsonObject.getString("gco_content");
        Integer gco_status = jsonObject.getInteger("gco_status");
        
        String cd = jsonObject.getString("cd");
        
    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String md = now.format(formatter);

    ;

        Greenerycomment greenerycomment = new Greenerycomment();
        greenerycomment.setGco_greeneryid(gco_greeneryid);
        greenerycomment.setGco_content(gco_content);
        greenerycomment.setGco_status(gco_status);
        
        greenerycomment.setCd(cd);
        greenerycomment.setMd(md);

        UpdateWrapper<Greenerycomment> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id",id);
        boolean isUpdate = greenerycommentService.update(greenerycomment,updateWrapper);
        return new RetJson<>(0, "success", greenerycomment);
    }

    @RequestMapping("/index")
    public RetJson  getGreenerycomment(HttpServletRequest request,
        @RequestParam(name = "pg", defaultValue = "1") String pg,
        @RequestParam(name = "limit", defaultValue = "10") String limit, 
    
        @RequestParam(name = "gco_greeneryid",defaultValue = "") String gco_greeneryid,
        @RequestParam(name = "gco_status",defaultValue = "") String gco_status,
        @RequestParam(name = "userid",defaultValue = "") String userid,
        @RequestParam(name = "cd",defaultValue = "") String cd,
        @RequestParam(name = "md",defaultValue = "") String md) {
        
        MPJLambdaWrapper<Greenerycomment> wrapper = new MPJLambdaWrapper<Greenerycomment>();
       
        
        wrapper.selectAll(Greenerycomment.class)
            .select(Greenery::getSmpgr_name)
            .leftJoin(Greenery.class, Greenery::getId, Greenerycomment::getGco_greeneryid)
            .select(User::getUser_name, User::getAvatar)
            .selectAs(User::getUser_name, "username")
            .selectAs(User::getAvatar, "useravatar")
            .leftJoin(User.class, User::getId, Greenerycomment::getUserid);


        wrapper.orderByDesc(Greenerycomment::getId);

        
        if ( !gco_greeneryid.isEmpty() ) wrapper.eq(Greenerycomment::getGco_greeneryid,gco_greeneryid); 
        if ( !gco_status.isEmpty() ) wrapper.eq(Greenerycomment::getGco_status,gco_status); 
        if ( !userid.isEmpty() ) wrapper.eq(Greenerycomment::getUserid,userid);
        if ( !cd.isEmpty() ) wrapper.ge(Greenerycomment::getCd, cd);

        if ( !md.isEmpty() ) wrapper.ge(Greenerycomment::getMd, md);
        if (GreeneryManagerScopeUtil.isGreeneryManager(request)) {
            List<Integer> greeneryIds = GreeneryManagerScopeUtil.getManagedGreeneryIds(
                request,
                greenerymanagerMapper,
                maintenanceplanMapper
            );
            if (greeneryIds.isEmpty()) {
                wrapper.eq(Greenerycomment::getId, -1);
            } else {
                wrapper.in(Greenerycomment::getGco_greeneryid, greeneryIds);
            }
        }

        
        IPage<GreenerycommentDto> pageParam = greenerycommentMapper.selectJoinPage(
        new Page<GreenerycommentDto>(Long.parseLong(pg), Long.parseLong(limit)),
        GreenerycommentDto.class,
        wrapper);
        List<GreenerycommentDto> records = pageParam.getRecords();//数据list集合
        long total = pageParam.getTotal();//获取总记录数
        long getCurrent = pageParam.getCurrent();
        // 分页查询 end
        GetResponse result = new GetResponse(getCurrent,  total,records);
        return new RetJson<>(0, "success", result);
    
    }

    
    @RequestMapping("/show")
    public  GreenerycommentDto getGreenerycommentById(HttpServletRequest request , @RequestParam(name = "id", defaultValue = "1") String id,
        @RequestParam(name = "pg", defaultValue = "1") String pg,
        @RequestParam(name = "limit", defaultValue = "10") String limit, 
    
        @RequestParam(name = "gco_greeneryid",defaultValue = "") String gco_greeneryid,
        @RequestParam(name = "gco_status",defaultValue = "") String gco_status,
        @RequestParam(name = "userid",defaultValue = "") String userid,
        @RequestParam(name = "cd",defaultValue = "") String cd,
        @RequestParam(name = "md",defaultValue = "") String md) {
         
        MPJLambdaWrapper<Greenerycomment> wrapper = new MPJLambdaWrapper<Greenerycomment>();
       
        
        wrapper.selectAll(Greenerycomment.class)
            .select(Greenery::getSmpgr_name)
            .leftJoin(Greenery.class, Greenery::getId, Greenerycomment::getGco_greeneryid)
            .select(User::getUser_name, User::getAvatar)
            .selectAs(User::getUser_name, "username")
            .selectAs(User::getAvatar, "useravatar")
            .leftJoin(User.class, User::getId, Greenerycomment::getUserid);

        wrapper.orderByDesc(Greenerycomment::getId);
        if ( !id.isEmpty() ) wrapper.eq(Greenerycomment::getId,id);
        
        if ( !gco_greeneryid.isEmpty() ) wrapper.eq(Greenerycomment::getGco_greeneryid,gco_greeneryid); 
        if ( !gco_status.isEmpty() ) wrapper.eq(Greenerycomment::getGco_status,gco_status); 
        if ( !userid.isEmpty() ) wrapper.eq(Greenerycomment::getUserid,userid);
        if ( !cd.isEmpty() ) wrapper.ge(Greenerycomment::getCd, cd);

        if ( !md.isEmpty() ) wrapper.ge(Greenerycomment::getMd, md);
        if (GreeneryManagerScopeUtil.isGreeneryManager(request)) {
            List<Integer> greeneryIds = GreeneryManagerScopeUtil.getManagedGreeneryIds(
                request,
                greenerymanagerMapper,
                maintenanceplanMapper
            );
            if (greeneryIds.isEmpty()) {
                wrapper.eq(Greenerycomment::getId, -1);
            } else {
                wrapper.in(Greenerycomment::getGco_greeneryid, greeneryIds);
            }
        }


        wrapper.last("LIMIT 1");
        List< GreenerycommentDto> resultList = greenerycommentMapper.selectJoinList( GreenerycommentDto.class, wrapper);
        
        if (resultList != null && !resultList.isEmpty()) {
            return resultList.get(0);
        } else {
           
            return null;
        }
        
    }

    
}
    
    
