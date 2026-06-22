package com.work.project.controller;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import com.work.project.bean.Greenery;
import com.work.project.bean.User;
import com.work.project.bean.Mapannotation;
import com.work.project.dto.MapannotationDto;
import com.work.project.mapper.GreenerymanagerMapper;
import com.work.project.mapper.MapannotationMapper;
import com.work.project.mapper.MaintenanceplanMapper;
import com.work.project.response.GetResponse;
import com.work.project.service.MapannotationService;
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
@RequestMapping("/mapannotation")
public class MapannotationController {

    
    @Autowired
    MapannotationService mapannotationService;
    @javax.annotation.Resource
    private MapannotationMapper mapannotationMapper;
    @javax.annotation.Resource
    private GreenerymanagerMapper greenerymanagerMapper;
    @javax.annotation.Resource
    private MaintenanceplanMapper maintenanceplanMapper;
    
    @RequestMapping("/store")
    public RetJson createMapannotation(HttpServletRequest request, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

        

                Integer ma_greeneryid = jsonObject.getInteger("ma_greeneryid");
        String ma_latitude = jsonObject.getString("ma_latitude");
        String ma_longitude = jsonObject.getString("ma_longitude");
        String ma_label = jsonObject.getString("ma_label");
        Integer userid = (Integer) request.getAttribute("user_id");
        
    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String cd = now.format(formatter);

    ;
        String md = jsonObject.getString("md");


        Mapannotation mapannotation = new Mapannotation();
        mapannotation.setMa_greeneryid(ma_greeneryid);
        mapannotation.setMa_latitude(ma_latitude);
        mapannotation.setMa_longitude(ma_longitude);
        mapannotation.setMa_label(ma_label);
        mapannotation.setUserid(userid);
        mapannotation.setCd(cd);
        mapannotation.setMd(md);

        mapannotationService.save(mapannotation);
        return new RetJson<>(0, "success", mapannotation);
    }
    
    @RequestMapping("/destroy")
    public RetJson removeMapannotationById (HttpServletRequest request, @RequestParam("id") Integer id){
        MPJLambdaWrapper<Mapannotation> wrapper = new MPJLambdaWrapper<Mapannotation>();
       
        
        wrapper.eq("id",id);
        boolean isDeleted = mapannotationService.remove(wrapper);
        return new RetJson<>(0, "success", isDeleted);
    }

    
    /**
     * 清空所有记录
     * @param request HTTP请求
     * @return 操作结果
     */
    @RequestMapping("/clear")
    public RetJson clearMapannotation(HttpServletRequest request) {
        try {
            MPJLambdaWrapper<Mapannotation> wrapper = new MPJLambdaWrapper<Mapannotation>();
       
        
            
            // 执行删除操作
            boolean isDeleted = mapannotationService.remove(wrapper);
            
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
    public RetJson updateMapannotationById(HttpServletRequest request, @RequestParam("id") Integer id, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

                Integer ma_greeneryid = jsonObject.getInteger("ma_greeneryid");
        String ma_latitude = jsonObject.getString("ma_latitude");
        String ma_longitude = jsonObject.getString("ma_longitude");
        String ma_label = jsonObject.getString("ma_label");
        
        String cd = jsonObject.getString("cd");
        
    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String md = now.format(formatter);

    ;

        Mapannotation mapannotation = new Mapannotation();
        mapannotation.setMa_greeneryid(ma_greeneryid);
        mapannotation.setMa_latitude(ma_latitude);
        mapannotation.setMa_longitude(ma_longitude);
        mapannotation.setMa_label(ma_label);
        
        mapannotation.setCd(cd);
        mapannotation.setMd(md);

        UpdateWrapper<Mapannotation> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id",id);
        boolean isUpdate = mapannotationService.update(mapannotation,updateWrapper);
        return new RetJson<>(0, "success", mapannotation);
    }

    @RequestMapping("/index")
    public RetJson  getMapannotation(HttpServletRequest request,
        @RequestParam(name = "pg", defaultValue = "1") String pg,
        @RequestParam(name = "limit", defaultValue = "10") String limit, 
    
        @RequestParam(name = "ma_greeneryid",defaultValue = "") String ma_greeneryid,
        @RequestParam(name = "ma_latitude",defaultValue = "") String ma_latitude,
        @RequestParam(name = "ma_longitude",defaultValue = "") String ma_longitude,
        @RequestParam(name = "ma_label",defaultValue = "") String ma_label,
        @RequestParam(name = "userid",defaultValue = "") String userid,
        @RequestParam(name = "cd",defaultValue = "") String cd,
        @RequestParam(name = "md",defaultValue = "") String md) {
        
        MPJLambdaWrapper<Mapannotation> wrapper = new MPJLambdaWrapper<Mapannotation>();
       
        
        wrapper.selectAll(Mapannotation.class)
            .select(Greenery::getSmpgr_name)
            .leftJoin(Greenery.class, Greenery::getId, Mapannotation::getMa_greeneryid)
            .select(User::getUser_name, User::getAvatar)
            .selectAs(User::getUser_name, "username")
            .selectAs(User::getAvatar, "useravatar")
            .leftJoin(User.class, User::getId, Mapannotation::getUserid);


        wrapper.orderByDesc(Mapannotation::getId);

        
        if ( !ma_greeneryid.isEmpty() ) wrapper.eq(Mapannotation::getMa_greeneryid,ma_greeneryid); 
        if ( !ma_latitude.isEmpty() ) wrapper.like(Mapannotation::getMa_latitude,ma_latitude);
        if ( !ma_longitude.isEmpty() ) wrapper.like(Mapannotation::getMa_longitude,ma_longitude);
        if ( !ma_label.isEmpty() ) wrapper.like(Mapannotation::getMa_label,ma_label);
        if ( !userid.isEmpty() ) wrapper.eq(Mapannotation::getUserid,userid);
        if ( !cd.isEmpty() ) wrapper.ge(Mapannotation::getCd, cd);

        if ( !md.isEmpty() ) wrapper.ge(Mapannotation::getMd, md);
        if (GreeneryManagerScopeUtil.isGreeneryManager(request)) {
            List<Integer> greeneryIds = GreeneryManagerScopeUtil.getManagedGreeneryIds(
                request,
                greenerymanagerMapper,
                maintenanceplanMapper
            );
            if (greeneryIds.isEmpty()) {
                wrapper.eq(Mapannotation::getId, -1);
            } else {
                wrapper.in(Mapannotation::getMa_greeneryid, greeneryIds);
            }
        }

        
        IPage<MapannotationDto> pageParam = mapannotationMapper.selectJoinPage(
        new Page<MapannotationDto>(Long.parseLong(pg), Long.parseLong(limit)),
        MapannotationDto.class,
        wrapper);
        List<MapannotationDto> records = pageParam.getRecords();//数据list集合
        long total = pageParam.getTotal();//获取总记录数
        long getCurrent = pageParam.getCurrent();
        // 分页查询 end
        GetResponse result = new GetResponse(getCurrent,  total,records);
        return new RetJson<>(0, "success", result);
    
    }

    
    @RequestMapping("/show")
    public  MapannotationDto getMapannotationById(HttpServletRequest request , @RequestParam(name = "id", defaultValue = "1") String id,
        @RequestParam(name = "pg", defaultValue = "1") String pg,
        @RequestParam(name = "limit", defaultValue = "10") String limit, 
    
        @RequestParam(name = "ma_greeneryid",defaultValue = "") String ma_greeneryid,
        @RequestParam(name = "ma_latitude",defaultValue = "") String ma_latitude,
        @RequestParam(name = "ma_longitude",defaultValue = "") String ma_longitude,
        @RequestParam(name = "ma_label",defaultValue = "") String ma_label,
        @RequestParam(name = "userid",defaultValue = "") String userid,
        @RequestParam(name = "cd",defaultValue = "") String cd,
        @RequestParam(name = "md",defaultValue = "") String md) {
         
        MPJLambdaWrapper<Mapannotation> wrapper = new MPJLambdaWrapper<Mapannotation>();
       
        
        wrapper.selectAll(Mapannotation.class)
            .select(Greenery::getSmpgr_name)
            .leftJoin(Greenery.class, Greenery::getId, Mapannotation::getMa_greeneryid)
            .select(User::getUser_name, User::getAvatar)
            .selectAs(User::getUser_name, "username")
            .selectAs(User::getAvatar, "useravatar")
            .leftJoin(User.class, User::getId, Mapannotation::getUserid);

        wrapper.orderByDesc(Mapannotation::getId);
        if ( !id.isEmpty() ) wrapper.eq(Mapannotation::getId,id);
        
        if ( !ma_greeneryid.isEmpty() ) wrapper.eq(Mapannotation::getMa_greeneryid,ma_greeneryid); 
        if ( !ma_latitude.isEmpty() ) wrapper.like(Mapannotation::getMa_latitude,ma_latitude);
        if ( !ma_longitude.isEmpty() ) wrapper.like(Mapannotation::getMa_longitude,ma_longitude);
        if ( !ma_label.isEmpty() ) wrapper.like(Mapannotation::getMa_label,ma_label);
        if ( !userid.isEmpty() ) wrapper.eq(Mapannotation::getUserid,userid);
        if ( !cd.isEmpty() ) wrapper.ge(Mapannotation::getCd, cd);

        if ( !md.isEmpty() ) wrapper.ge(Mapannotation::getMd, md);
        if (GreeneryManagerScopeUtil.isGreeneryManager(request)) {
            List<Integer> greeneryIds = GreeneryManagerScopeUtil.getManagedGreeneryIds(
                request,
                greenerymanagerMapper,
                maintenanceplanMapper
            );
            if (greeneryIds.isEmpty()) {
                wrapper.eq(Mapannotation::getId, -1);
            } else {
                wrapper.in(Mapannotation::getMa_greeneryid, greeneryIds);
            }
        }


        wrapper.last("LIMIT 1");
        List< MapannotationDto> resultList = mapannotationMapper.selectJoinList( MapannotationDto.class, wrapper);
        
        if (resultList != null && !resultList.isEmpty()) {
            return resultList.get(0);
        } else {
           
            return null;
        }
        
    }

    
}
    
    
