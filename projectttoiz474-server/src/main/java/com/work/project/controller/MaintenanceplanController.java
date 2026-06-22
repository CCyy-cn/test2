package com.work.project.controller;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import com.work.project.bean.Greenery;import com.work.project.bean.Greenerymanager;
import com.work.project.bean.User;
import com.work.project.bean.Maintenanceplan;
import com.work.project.dto.MaintenanceplanDto;
import com.work.project.mapper.GreenerymanagerMapper;
import com.work.project.mapper.MaintenanceplanMapper;
import com.work.project.response.GetResponse;
import com.work.project.service.MaintenanceplanService;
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
@RequestMapping("/maintenanceplan")
public class MaintenanceplanController {

    
    @Autowired
    MaintenanceplanService maintenanceplanService;
    @javax.annotation.Resource
    private MaintenanceplanMapper maintenanceplanMapper;
    @javax.annotation.Resource
    private GreenerymanagerMapper greenerymanagerMapper;
    
    @RequestMapping("/store")
    public RetJson createMaintenanceplan(HttpServletRequest request, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

        

        String mp_title = jsonObject.getString("mp_title");
        Integer mp_greeneryid = jsonObject.getInteger("mp_greeneryid");
        Integer mp_managerid = jsonObject.getInteger("mp_managerid");
        String mp_startdate = jsonObject.getString("mp_startdate");
        String mp_enddate = jsonObject.getString("mp_enddate");
        String mp_content = jsonObject.getString("mp_content");
        Integer mp_status = jsonObject.getInteger("mp_status");
        Integer userid = (Integer) request.getAttribute("user_id");
        if (GreeneryManagerScopeUtil.isGreeneryManager(request)) {
            Integer currentManagerId = GreeneryManagerScopeUtil.getCurrentManagerId(request, greenerymanagerMapper);
            if (currentManagerId == null) {
                return new RetJson<>(1, "当前账号未绑定绿化管理员信息", null);
            }
            mp_managerid = currentManagerId;
        }
        
    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String cd = now.format(formatter);

    ;
        String md = jsonObject.getString("md");


        Maintenanceplan maintenanceplan = new Maintenanceplan();
        maintenanceplan.setMp_title(mp_title);
        maintenanceplan.setMp_greeneryid(mp_greeneryid);
        maintenanceplan.setMp_managerid(mp_managerid);
        maintenanceplan.setMp_startdate(mp_startdate);
        maintenanceplan.setMp_enddate(mp_enddate);
        maintenanceplan.setMp_content(mp_content);
        maintenanceplan.setMp_status(mp_status);
        maintenanceplan.setUserid(userid);
        maintenanceplan.setCd(cd);
        maintenanceplan.setMd(md);

        maintenanceplanService.save(maintenanceplan);
        return new RetJson<>(0, "success", maintenanceplan);
    }
    
    @RequestMapping("/destroy")
    public RetJson removeMaintenanceplanById (HttpServletRequest request, @RequestParam("id") Integer id){
        MPJLambdaWrapper<Maintenanceplan> wrapper = new MPJLambdaWrapper<Maintenanceplan>();
       
        
        wrapper.eq("id",id);
        boolean isDeleted = maintenanceplanService.remove(wrapper);
        return new RetJson<>(0, "success", isDeleted);
    }

    
    /**
     * 清空所有记录
     * @param request HTTP请求
     * @return 操作结果
     */
    @RequestMapping("/clear")
    public RetJson clearMaintenanceplan(HttpServletRequest request) {
        try {
            MPJLambdaWrapper<Maintenanceplan> wrapper = new MPJLambdaWrapper<Maintenanceplan>();
       
        
            
            // 执行删除操作
            boolean isDeleted = maintenanceplanService.remove(wrapper);
            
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
    public RetJson updateMaintenanceplanById(HttpServletRequest request, @RequestParam("id") Integer id, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

                String mp_title = jsonObject.getString("mp_title");
        Integer mp_greeneryid = jsonObject.getInteger("mp_greeneryid");
        Integer mp_managerid = jsonObject.getInteger("mp_managerid");
        String mp_startdate = jsonObject.getString("mp_startdate");
        String mp_enddate = jsonObject.getString("mp_enddate");
        String mp_content = jsonObject.getString("mp_content");
        Integer mp_status = jsonObject.getInteger("mp_status");
        
        String cd = jsonObject.getString("cd");
        
    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String md = now.format(formatter);

    ;

        Maintenanceplan maintenanceplan = new Maintenanceplan();
        maintenanceplan.setMp_title(mp_title);
        maintenanceplan.setMp_greeneryid(mp_greeneryid);
        maintenanceplan.setMp_managerid(mp_managerid);
        maintenanceplan.setMp_startdate(mp_startdate);
        maintenanceplan.setMp_enddate(mp_enddate);
        maintenanceplan.setMp_content(mp_content);
        maintenanceplan.setMp_status(mp_status);
        
        maintenanceplan.setCd(cd);
        maintenanceplan.setMd(md);

        UpdateWrapper<Maintenanceplan> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id",id);
        boolean isUpdate = maintenanceplanService.update(maintenanceplan,updateWrapper);
        return new RetJson<>(0, "success", maintenanceplan);
    }

    @RequestMapping("/index")
    public RetJson  getMaintenanceplan(HttpServletRequest request,
        @RequestParam(name = "pg", defaultValue = "1") String pg,
        @RequestParam(name = "limit", defaultValue = "10") String limit, 
    
        @RequestParam(name = "mp_title",defaultValue = "") String mp_title,
        @RequestParam(name = "mp_greeneryid",defaultValue = "") String mp_greeneryid,
        @RequestParam(name = "mp_managerid",defaultValue = "") String mp_managerid,
        @RequestParam(name = "mp_startdate",defaultValue = "") String mp_startdate,
        @RequestParam(name = "mp_enddate",defaultValue = "") String mp_enddate,
        @RequestParam(name = "mp_status",defaultValue = "") String mp_status,
        @RequestParam(name = "userid",defaultValue = "") String userid,
        @RequestParam(name = "cd",defaultValue = "") String cd,
        @RequestParam(name = "md",defaultValue = "") String md) {
        
        MPJLambdaWrapper<Maintenanceplan> wrapper = new MPJLambdaWrapper<Maintenanceplan>();
       
        
        wrapper.selectAll(Maintenanceplan.class)
            .select(Greenery::getSmpgr_name)
            .leftJoin(Greenery.class, Greenery::getId, Maintenanceplan::getMp_greeneryid)
            .select(Greenerymanager::getVfzgm_nick,Greenerymanager::getQeagm_phone)
            .leftJoin(Greenerymanager.class, Greenerymanager::getId, Maintenanceplan::getMp_managerid)
            .select(User::getUser_name, User::getAvatar)
            .selectAs(User::getUser_name, "username")
            .selectAs(User::getAvatar, "useravatar")
            .leftJoin(User.class, User::getId, Maintenanceplan::getUserid);


        wrapper.orderByDesc(Maintenanceplan::getId);

        
        if ( !mp_title.isEmpty() ) wrapper.like(Maintenanceplan::getMp_title,mp_title);
        if ( !mp_greeneryid.isEmpty() ) wrapper.eq(Maintenanceplan::getMp_greeneryid,mp_greeneryid); 
        if ( !mp_managerid.isEmpty() ) wrapper.eq(Maintenanceplan::getMp_managerid,mp_managerid); 
        if ( !mp_startdate.isEmpty() ) wrapper.like(Maintenanceplan::getMp_startdate,mp_startdate);
        if ( !mp_enddate.isEmpty() ) wrapper.like(Maintenanceplan::getMp_enddate,mp_enddate);
        if ( !mp_status.isEmpty() ) wrapper.eq(Maintenanceplan::getMp_status,mp_status); 
        if ( !userid.isEmpty() ) wrapper.eq(Maintenanceplan::getUserid,userid);
        if ( !cd.isEmpty() ) wrapper.ge(Maintenanceplan::getCd, cd);

        if ( !md.isEmpty() ) wrapper.ge(Maintenanceplan::getMd, md);
        if (GreeneryManagerScopeUtil.isGreeneryManager(request)) {
            Integer currentManagerId = GreeneryManagerScopeUtil.getCurrentManagerId(request, greenerymanagerMapper);
            if (currentManagerId != null) {
                wrapper.eq(Maintenanceplan::getMp_managerid, currentManagerId);
            } else {
                wrapper.eq(Maintenanceplan::getId, -1);
            }
        }

        
        IPage<MaintenanceplanDto> pageParam = maintenanceplanMapper.selectJoinPage(
        new Page<MaintenanceplanDto>(Long.parseLong(pg), Long.parseLong(limit)),
        MaintenanceplanDto.class,
        wrapper);
        List<MaintenanceplanDto> records = pageParam.getRecords();//数据list集合
        long total = pageParam.getTotal();//获取总记录数
        long getCurrent = pageParam.getCurrent();
        // 分页查询 end
        GetResponse result = new GetResponse(getCurrent,  total,records);
        return new RetJson<>(0, "success", result);
    
    }

    
    @RequestMapping("/show")
    public  MaintenanceplanDto getMaintenanceplanById(HttpServletRequest request , @RequestParam(name = "id", defaultValue = "1") String id,
        @RequestParam(name = "pg", defaultValue = "1") String pg,
        @RequestParam(name = "limit", defaultValue = "10") String limit, 
    
        @RequestParam(name = "mp_title",defaultValue = "") String mp_title,
        @RequestParam(name = "mp_greeneryid",defaultValue = "") String mp_greeneryid,
        @RequestParam(name = "mp_managerid",defaultValue = "") String mp_managerid,
        @RequestParam(name = "mp_startdate",defaultValue = "") String mp_startdate,
        @RequestParam(name = "mp_enddate",defaultValue = "") String mp_enddate,
        @RequestParam(name = "mp_status",defaultValue = "") String mp_status,
        @RequestParam(name = "userid",defaultValue = "") String userid,
        @RequestParam(name = "cd",defaultValue = "") String cd,
        @RequestParam(name = "md",defaultValue = "") String md) {
         
        MPJLambdaWrapper<Maintenanceplan> wrapper = new MPJLambdaWrapper<Maintenanceplan>();
       
        
        wrapper.selectAll(Maintenanceplan.class)
            .select(Greenery::getSmpgr_name)
            .leftJoin(Greenery.class, Greenery::getId, Maintenanceplan::getMp_greeneryid)
            .select(Greenerymanager::getVfzgm_nick,Greenerymanager::getQeagm_phone)
            .leftJoin(Greenerymanager.class, Greenerymanager::getId, Maintenanceplan::getMp_managerid)
            .select(User::getUser_name, User::getAvatar)
            .selectAs(User::getUser_name, "username")
            .selectAs(User::getAvatar, "useravatar")
            .leftJoin(User.class, User::getId, Maintenanceplan::getUserid);

        wrapper.orderByDesc(Maintenanceplan::getId);
        if ( !id.isEmpty() ) wrapper.eq(Maintenanceplan::getId,id);
        
        if ( !mp_title.isEmpty() ) wrapper.like(Maintenanceplan::getMp_title,mp_title);
        if ( !mp_greeneryid.isEmpty() ) wrapper.eq(Maintenanceplan::getMp_greeneryid,mp_greeneryid); 
        if ( !mp_managerid.isEmpty() ) wrapper.eq(Maintenanceplan::getMp_managerid,mp_managerid); 
        if ( !mp_startdate.isEmpty() ) wrapper.like(Maintenanceplan::getMp_startdate,mp_startdate);
        if ( !mp_enddate.isEmpty() ) wrapper.like(Maintenanceplan::getMp_enddate,mp_enddate);
        if ( !mp_status.isEmpty() ) wrapper.eq(Maintenanceplan::getMp_status,mp_status); 
        if ( !userid.isEmpty() ) wrapper.eq(Maintenanceplan::getUserid,userid);
        if ( !cd.isEmpty() ) wrapper.ge(Maintenanceplan::getCd, cd);

        if ( !md.isEmpty() ) wrapper.ge(Maintenanceplan::getMd, md);
        if (GreeneryManagerScopeUtil.isGreeneryManager(request)) {
            Integer currentManagerId = GreeneryManagerScopeUtil.getCurrentManagerId(request, greenerymanagerMapper);
            if (currentManagerId != null) {
                wrapper.eq(Maintenanceplan::getMp_managerid, currentManagerId);
            } else {
                wrapper.eq(Maintenanceplan::getId, -1);
            }
        }


        wrapper.last("LIMIT 1");
        List< MaintenanceplanDto> resultList = maintenanceplanMapper.selectJoinList( MaintenanceplanDto.class, wrapper);
        
        if (resultList != null && !resultList.isEmpty()) {
            return resultList.get(0);
        } else {
           
            return null;
        }
        
    }

    
}
    
    
