package com.work.project.controller;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import com.work.project.bean.Maintenanceplan;
import com.work.project.bean.User;
import com.work.project.bean.Maintenancereport;
import com.work.project.dto.MaintenancereportDto;
import com.work.project.mapper.GreenerymanagerMapper;
import com.work.project.mapper.MaintenancereportMapper;
import com.work.project.response.GetResponse;
import com.work.project.service.MaintenancereportService;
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
@RequestMapping("/maintenancereport")
public class MaintenancereportController {

    
    @Autowired
    MaintenancereportService maintenancereportService;
    @javax.annotation.Resource
    private MaintenancereportMapper maintenancereportMapper;
    @javax.annotation.Resource
    private GreenerymanagerMapper greenerymanagerMapper;
    
    @RequestMapping("/store")
    public RetJson createMaintenancereport(HttpServletRequest request, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

        

                Integer mr_planid = jsonObject.getInteger("mr_planid");
        String mr_content = jsonObject.getString("mr_content");
        String mr_imgs = jsonObject.getString("mr_imgs");
        String mr_feedback = jsonObject.getString("mr_feedback");
        Integer mr_status = jsonObject.getInteger("mr_status");
        Integer userid = (Integer) request.getAttribute("user_id");
        
    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String cd = now.format(formatter);

    ;
        String md = jsonObject.getString("md");


        Maintenancereport maintenancereport = new Maintenancereport();
        maintenancereport.setMr_planid(mr_planid);
        maintenancereport.setMr_content(mr_content);
        maintenancereport.setMr_imgs(mr_imgs);
        maintenancereport.setMr_feedback(mr_feedback);
        maintenancereport.setMr_status(mr_status);
        maintenancereport.setUserid(userid);
        maintenancereport.setCd(cd);
        maintenancereport.setMd(md);

        maintenancereportService.save(maintenancereport);
        return new RetJson<>(0, "success", maintenancereport);
    }
    
    @RequestMapping("/destroy")
    public RetJson removeMaintenancereportById (HttpServletRequest request, @RequestParam("id") Integer id){
        MPJLambdaWrapper<Maintenancereport> wrapper = new MPJLambdaWrapper<Maintenancereport>();
       
        
        wrapper.eq("id",id);
        boolean isDeleted = maintenancereportService.remove(wrapper);
        return new RetJson<>(0, "success", isDeleted);
    }

    
    /**
     * 清空所有记录
     * @param request HTTP请求
     * @return 操作结果
     */
    @RequestMapping("/clear")
    public RetJson clearMaintenancereport(HttpServletRequest request) {
        try {
            MPJLambdaWrapper<Maintenancereport> wrapper = new MPJLambdaWrapper<Maintenancereport>();
       
        
            
            // 执行删除操作
            boolean isDeleted = maintenancereportService.remove(wrapper);
            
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
    public RetJson updateMaintenancereportById(HttpServletRequest request, @RequestParam("id") Integer id, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

                Integer mr_planid = jsonObject.getInteger("mr_planid");
        String mr_content = jsonObject.getString("mr_content");
        String mr_imgs = jsonObject.getString("mr_imgs");
        String mr_feedback = jsonObject.getString("mr_feedback");
        Integer mr_status = jsonObject.getInteger("mr_status");
        
        String cd = jsonObject.getString("cd");
        
    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String md = now.format(formatter);

    ;

        Maintenancereport maintenancereport = new Maintenancereport();
        maintenancereport.setMr_planid(mr_planid);
        maintenancereport.setMr_content(mr_content);
        maintenancereport.setMr_imgs(mr_imgs);
        maintenancereport.setMr_feedback(mr_feedback);
        maintenancereport.setMr_status(mr_status);
        
        maintenancereport.setCd(cd);
        maintenancereport.setMd(md);

        UpdateWrapper<Maintenancereport> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id",id);
        boolean isUpdate = maintenancereportService.update(maintenancereport,updateWrapper);
        return new RetJson<>(0, "success", maintenancereport);
    }

    @RequestMapping("/index")
    public RetJson  getMaintenancereport(HttpServletRequest request,
        @RequestParam(name = "pg", defaultValue = "1") String pg,
        @RequestParam(name = "limit", defaultValue = "10") String limit, 
    
        @RequestParam(name = "mr_planid",defaultValue = "") String mr_planid,
        @RequestParam(name = "mr_status",defaultValue = "") String mr_status,
        @RequestParam(name = "userid",defaultValue = "") String userid,
        @RequestParam(name = "cd",defaultValue = "") String cd,
        @RequestParam(name = "md",defaultValue = "") String md) {
        
        MPJLambdaWrapper<Maintenancereport> wrapper = new MPJLambdaWrapper<Maintenancereport>();
       
        
        wrapper.selectAll(Maintenancereport.class)
            .select(Maintenanceplan::getMp_title,Maintenanceplan::getMp_greeneryid,Maintenanceplan::getMp_managerid,Maintenanceplan::getMp_startdate,Maintenanceplan::getMp_enddate,Maintenanceplan::getMp_content,Maintenanceplan::getMp_status)
            .leftJoin(Maintenanceplan.class, Maintenanceplan::getId, Maintenancereport::getMr_planid)
            .select(User::getUser_name, User::getAvatar)
            .selectAs(User::getUser_name, "username")
            .selectAs(User::getAvatar, "useravatar")
            .leftJoin(User.class, User::getId, Maintenancereport::getUserid);


        wrapper.orderByDesc(Maintenancereport::getId);

        
        if ( !mr_planid.isEmpty() ) wrapper.eq(Maintenancereport::getMr_planid,mr_planid); 
        if ( !mr_status.isEmpty() ) wrapper.eq(Maintenancereport::getMr_status,mr_status); 
        if ( !userid.isEmpty() ) wrapper.eq(Maintenancereport::getUserid,userid);
        if ( !cd.isEmpty() ) wrapper.ge(Maintenancereport::getCd, cd);

        if ( !md.isEmpty() ) wrapper.ge(Maintenancereport::getMd, md);
        if (GreeneryManagerScopeUtil.isGreeneryManager(request)) {
            Integer currentManagerId = GreeneryManagerScopeUtil.getCurrentManagerId(request, greenerymanagerMapper);
            if (currentManagerId != null) {
                wrapper.eq(Maintenanceplan::getMp_managerid, currentManagerId);
            } else {
                wrapper.eq(Maintenancereport::getId, -1);
            }
        }

        
        IPage<MaintenancereportDto> pageParam = maintenancereportMapper.selectJoinPage(
        new Page<MaintenancereportDto>(Long.parseLong(pg), Long.parseLong(limit)),
        MaintenancereportDto.class,
        wrapper);
        List<MaintenancereportDto> records = pageParam.getRecords();//数据list集合
        long total = pageParam.getTotal();//获取总记录数
        long getCurrent = pageParam.getCurrent();
        // 分页查询 end
        GetResponse result = new GetResponse(getCurrent,  total,records);
        return new RetJson<>(0, "success", result);
    
    }

    
    @RequestMapping("/show")
    public  MaintenancereportDto getMaintenancereportById(HttpServletRequest request , @RequestParam(name = "id", defaultValue = "1") String id,
        @RequestParam(name = "pg", defaultValue = "1") String pg,
        @RequestParam(name = "limit", defaultValue = "10") String limit, 
    
        @RequestParam(name = "mr_planid",defaultValue = "") String mr_planid,
        @RequestParam(name = "mr_status",defaultValue = "") String mr_status,
        @RequestParam(name = "userid",defaultValue = "") String userid,
        @RequestParam(name = "cd",defaultValue = "") String cd,
        @RequestParam(name = "md",defaultValue = "") String md) {
         
        MPJLambdaWrapper<Maintenancereport> wrapper = new MPJLambdaWrapper<Maintenancereport>();
       
        
        wrapper.selectAll(Maintenancereport.class)
            .select(Maintenanceplan::getMp_title,Maintenanceplan::getMp_greeneryid,Maintenanceplan::getMp_managerid,Maintenanceplan::getMp_startdate,Maintenanceplan::getMp_enddate,Maintenanceplan::getMp_content,Maintenanceplan::getMp_status)
            .leftJoin(Maintenanceplan.class, Maintenanceplan::getId, Maintenancereport::getMr_planid)
            .select(User::getUser_name, User::getAvatar)
            .selectAs(User::getUser_name, "username")
            .selectAs(User::getAvatar, "useravatar")
            .leftJoin(User.class, User::getId, Maintenancereport::getUserid);

        wrapper.orderByDesc(Maintenancereport::getId);
        if ( !id.isEmpty() ) wrapper.eq(Maintenancereport::getId,id);
        
        if ( !mr_planid.isEmpty() ) wrapper.eq(Maintenancereport::getMr_planid,mr_planid); 
        if ( !mr_status.isEmpty() ) wrapper.eq(Maintenancereport::getMr_status,mr_status); 
        if ( !userid.isEmpty() ) wrapper.eq(Maintenancereport::getUserid,userid);
        if ( !cd.isEmpty() ) wrapper.ge(Maintenancereport::getCd, cd);

        if ( !md.isEmpty() ) wrapper.ge(Maintenancereport::getMd, md);
        if (GreeneryManagerScopeUtil.isGreeneryManager(request)) {
            Integer currentManagerId = GreeneryManagerScopeUtil.getCurrentManagerId(request, greenerymanagerMapper);
            if (currentManagerId != null) {
                wrapper.eq(Maintenanceplan::getMp_managerid, currentManagerId);
            } else {
                wrapper.eq(Maintenancereport::getId, -1);
            }
        }


        wrapper.last("LIMIT 1");
        List< MaintenancereportDto> resultList = maintenancereportMapper.selectJoinList( MaintenancereportDto.class, wrapper);
        
        if (resultList != null && !resultList.isEmpty()) {
            return resultList.get(0);
        } else {
           
            return null;
        }
        
    }

    
}
    
    
