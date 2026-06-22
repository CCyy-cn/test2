package com.work.project.controller;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import com.work.project.bean.Greenerycategory;import com.work.project.bean.Greeneryarea;
import com.work.project.bean.User;
import com.work.project.bean.Greenery;
import com.work.project.dto.GreeneryDto;
import com.work.project.mapper.GreeneryMapper;
import com.work.project.mapper.GreenerymanagerMapper;
import com.work.project.mapper.MaintenanceplanMapper;
import com.work.project.response.GetResponse;
import com.work.project.service.GreeneryService;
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
@RequestMapping("/greenery")
public class GreeneryController {

    
    @Autowired
    GreeneryService greeneryService;
    @javax.annotation.Resource
    private GreeneryMapper greeneryMapper;
    @javax.annotation.Resource
    private GreenerymanagerMapper greenerymanagerMapper;
    @javax.annotation.Resource
    private MaintenanceplanMapper maintenanceplanMapper;
    
    @RequestMapping("/store")
    public RetJson createGreenery(HttpServletRequest request, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

        

                Integer gr_categoryid = jsonObject.getInteger("gr_categoryid");
        Integer gr_areaid = jsonObject.getInteger("gr_areaid");
        String gr_scientificname = jsonObject.getString("gr_scientificname");
        String gr_family = jsonObject.getString("gr_family");
        String gr_characteristic = jsonObject.getString("gr_characteristic");
        String gr_habitat = jsonObject.getString("gr_habitat");
        String gr_value = jsonObject.getString("gr_value");
        String gr_temperature = jsonObject.getString("gr_temperature");
        String gr_light = jsonObject.getString("gr_light");
        String gr_watering = jsonObject.getString("gr_watering");
        Integer gr_difficulty = jsonObject.getInteger("gr_difficulty");
        String gr_imgs = jsonObject.getString("gr_imgs");
        String gr_latitude = jsonObject.getString("gr_latitude");
        String gr_longitude = jsonObject.getString("gr_longitude");
        Integer gr_status = jsonObject.getInteger("gr_status");
        String smpgr_name = jsonObject.getString("smpgr_name");
        String umngr_cover = jsonObject.getString("umngr_cover");
        Integer userid = (Integer) request.getAttribute("user_id");
        
    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String cd = now.format(formatter);

    ;
        String md = jsonObject.getString("md");


        Greenery greenery = new Greenery();
        greenery.setGr_categoryid(gr_categoryid);
        greenery.setGr_areaid(gr_areaid);
        greenery.setGr_scientificname(gr_scientificname);
        greenery.setGr_family(gr_family);
        greenery.setGr_characteristic(gr_characteristic);
        greenery.setGr_habitat(gr_habitat);
        greenery.setGr_value(gr_value);
        greenery.setGr_temperature(gr_temperature);
        greenery.setGr_light(gr_light);
        greenery.setGr_watering(gr_watering);
        greenery.setGr_difficulty(gr_difficulty);
        greenery.setGr_imgs(gr_imgs);
        greenery.setGr_latitude(gr_latitude);
        greenery.setGr_longitude(gr_longitude);
        greenery.setGr_status(gr_status);
        greenery.setSmpgr_name(smpgr_name);
        greenery.setUmngr_cover(umngr_cover);
        greenery.setUserid(userid);
        greenery.setCd(cd);
        greenery.setMd(md);

        greeneryService.save(greenery);
        return new RetJson<>(0, "success", greenery);
    }
    
    @RequestMapping("/destroy")
    public RetJson removeGreeneryById (HttpServletRequest request, @RequestParam("id") Integer id){
        MPJLambdaWrapper<Greenery> wrapper = new MPJLambdaWrapper<Greenery>();
       
        
        wrapper.eq("id",id);
        boolean isDeleted = greeneryService.remove(wrapper);
        return new RetJson<>(0, "success", isDeleted);
    }

    
    /**
     * 清空所有记录
     * @param request HTTP请求
     * @return 操作结果
     */
    @RequestMapping("/clear")
    public RetJson clearGreenery(HttpServletRequest request) {
        try {
            MPJLambdaWrapper<Greenery> wrapper = new MPJLambdaWrapper<Greenery>();
       
        
            
            // 执行删除操作
            boolean isDeleted = greeneryService.remove(wrapper);
            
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
    public RetJson updateGreeneryById(HttpServletRequest request, @RequestParam("id") Integer id, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

                Integer gr_categoryid = jsonObject.getInteger("gr_categoryid");
        Integer gr_areaid = jsonObject.getInteger("gr_areaid");
        String gr_scientificname = jsonObject.getString("gr_scientificname");
        String gr_family = jsonObject.getString("gr_family");
        String gr_characteristic = jsonObject.getString("gr_characteristic");
        String gr_habitat = jsonObject.getString("gr_habitat");
        String gr_value = jsonObject.getString("gr_value");
        String gr_temperature = jsonObject.getString("gr_temperature");
        String gr_light = jsonObject.getString("gr_light");
        String gr_watering = jsonObject.getString("gr_watering");
        Integer gr_difficulty = jsonObject.getInteger("gr_difficulty");
        String gr_imgs = jsonObject.getString("gr_imgs");
        String gr_latitude = jsonObject.getString("gr_latitude");
        String gr_longitude = jsonObject.getString("gr_longitude");
        Integer gr_status = jsonObject.getInteger("gr_status");
        String smpgr_name = jsonObject.getString("smpgr_name");
        String umngr_cover = jsonObject.getString("umngr_cover");
        
        String cd = jsonObject.getString("cd");
        
    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String md = now.format(formatter);

    ;

        Greenery greenery = new Greenery();
        greenery.setGr_categoryid(gr_categoryid);
        greenery.setGr_areaid(gr_areaid);
        greenery.setGr_scientificname(gr_scientificname);
        greenery.setGr_family(gr_family);
        greenery.setGr_characteristic(gr_characteristic);
        greenery.setGr_habitat(gr_habitat);
        greenery.setGr_value(gr_value);
        greenery.setGr_temperature(gr_temperature);
        greenery.setGr_light(gr_light);
        greenery.setGr_watering(gr_watering);
        greenery.setGr_difficulty(gr_difficulty);
        greenery.setGr_imgs(gr_imgs);
        greenery.setGr_latitude(gr_latitude);
        greenery.setGr_longitude(gr_longitude);
        greenery.setGr_status(gr_status);
        greenery.setSmpgr_name(smpgr_name);
        greenery.setUmngr_cover(umngr_cover);
        
        greenery.setCd(cd);
        greenery.setMd(md);

        UpdateWrapper<Greenery> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id",id);
        boolean isUpdate = greeneryService.update(greenery,updateWrapper);
        return new RetJson<>(0, "success", greenery);
    }

    @RequestMapping("/index")
    public RetJson  getGreenery(HttpServletRequest request,
        @RequestParam(name = "pg", defaultValue = "1") String pg,
        @RequestParam(name = "limit", defaultValue = "10") String limit, 
    
        @RequestParam(name = "gr_categoryid",defaultValue = "") String gr_categoryid,
        @RequestParam(name = "gr_areaid",defaultValue = "") String gr_areaid,
        @RequestParam(name = "gr_scientificname",defaultValue = "") String gr_scientificname,
        @RequestParam(name = "gr_family",defaultValue = "") String gr_family,
        @RequestParam(name = "gr_temperature",defaultValue = "") String gr_temperature,
        @RequestParam(name = "gr_light",defaultValue = "") String gr_light,
        @RequestParam(name = "gr_watering",defaultValue = "") String gr_watering,
        @RequestParam(name = "gr_difficulty",defaultValue = "") String gr_difficulty,
        @RequestParam(name = "gr_latitude",defaultValue = "") String gr_latitude,
        @RequestParam(name = "gr_longitude",defaultValue = "") String gr_longitude,
        @RequestParam(name = "gr_status",defaultValue = "") String gr_status,
        @RequestParam(name = "smpgr_name",defaultValue = "") String smpgr_name,
        @RequestParam(name = "userid",defaultValue = "") String userid,
        @RequestParam(name = "cd",defaultValue = "") String cd,
        @RequestParam(name = "md",defaultValue = "") String md) {
        
        MPJLambdaWrapper<Greenery> wrapper = new MPJLambdaWrapper<Greenery>();
       
        
        wrapper.selectAll(Greenery.class)
            .select(Greenerycategory::getVnzgc_name)
            .leftJoin(Greenerycategory.class, Greenerycategory::getId, Greenery::getGr_categoryid)
            .select(Greeneryarea::getGa_name,Greeneryarea::getGa_location,Greeneryarea::getGa_remark)
            .leftJoin(Greeneryarea.class, Greeneryarea::getId, Greenery::getGr_areaid)
            .select(User::getUser_name, User::getAvatar)
            .selectAs(User::getUser_name, "username")
            .selectAs(User::getAvatar, "useravatar")
            .leftJoin(User.class, User::getId, Greenery::getUserid);


        wrapper.orderByDesc(Greenery::getId);

        
        if ( !gr_categoryid.isEmpty() ) wrapper.eq(Greenery::getGr_categoryid,gr_categoryid); 
        if ( !gr_areaid.isEmpty() ) wrapper.eq(Greenery::getGr_areaid,gr_areaid); 
        if ( !gr_scientificname.isEmpty() ) wrapper.like(Greenery::getGr_scientificname,gr_scientificname);
        if ( !gr_family.isEmpty() ) wrapper.like(Greenery::getGr_family,gr_family);
        if ( !gr_temperature.isEmpty() ) wrapper.like(Greenery::getGr_temperature,gr_temperature);
        if ( !gr_light.isEmpty() ) wrapper.like(Greenery::getGr_light,gr_light);
        if ( !gr_watering.isEmpty() ) wrapper.like(Greenery::getGr_watering,gr_watering);
        if ( !gr_difficulty.isEmpty() ) wrapper.eq(Greenery::getGr_difficulty,gr_difficulty); 
        if ( !gr_latitude.isEmpty() ) wrapper.like(Greenery::getGr_latitude,gr_latitude);
        if ( !gr_longitude.isEmpty() ) wrapper.like(Greenery::getGr_longitude,gr_longitude);
        if ( !gr_status.isEmpty() ) wrapper.eq(Greenery::getGr_status,gr_status); 
        if ( !smpgr_name.isEmpty() ) wrapper.like(Greenery::getSmpgr_name,smpgr_name);
        if ( !userid.isEmpty() ) wrapper.eq(Greenery::getUserid,userid);
        if ( !cd.isEmpty() ) wrapper.ge(Greenery::getCd, cd);

        if ( !md.isEmpty() ) wrapper.ge(Greenery::getMd, md);
        if (GreeneryManagerScopeUtil.isGreeneryManager(request)) {
            List<Integer> greeneryIds = GreeneryManagerScopeUtil.getManagedGreeneryIds(
                request,
                greenerymanagerMapper,
                maintenanceplanMapper
            );
            if (greeneryIds.isEmpty()) {
                wrapper.eq(Greenery::getId, -1);
            } else {
                wrapper.in(Greenery::getId, greeneryIds);
            }
        }

        
        IPage<GreeneryDto> pageParam = greeneryMapper.selectJoinPage(
        new Page<GreeneryDto>(Long.parseLong(pg), Long.parseLong(limit)),
        GreeneryDto.class,
        wrapper);
        List<GreeneryDto> records = pageParam.getRecords();//数据list集合
        long total = pageParam.getTotal();//获取总记录数
        long getCurrent = pageParam.getCurrent();
        // 分页查询 end
        GetResponse result = new GetResponse(getCurrent,  total,records);
        return new RetJson<>(0, "success", result);
    
    }

    
    @RequestMapping("/show")
    public  GreeneryDto getGreeneryById(HttpServletRequest request , @RequestParam(name = "id", defaultValue = "1") String id,
        @RequestParam(name = "pg", defaultValue = "1") String pg,
        @RequestParam(name = "limit", defaultValue = "10") String limit, 
    
        @RequestParam(name = "gr_categoryid",defaultValue = "") String gr_categoryid,
        @RequestParam(name = "gr_areaid",defaultValue = "") String gr_areaid,
        @RequestParam(name = "gr_scientificname",defaultValue = "") String gr_scientificname,
        @RequestParam(name = "gr_family",defaultValue = "") String gr_family,
        @RequestParam(name = "gr_temperature",defaultValue = "") String gr_temperature,
        @RequestParam(name = "gr_light",defaultValue = "") String gr_light,
        @RequestParam(name = "gr_watering",defaultValue = "") String gr_watering,
        @RequestParam(name = "gr_difficulty",defaultValue = "") String gr_difficulty,
        @RequestParam(name = "gr_latitude",defaultValue = "") String gr_latitude,
        @RequestParam(name = "gr_longitude",defaultValue = "") String gr_longitude,
        @RequestParam(name = "gr_status",defaultValue = "") String gr_status,
        @RequestParam(name = "smpgr_name",defaultValue = "") String smpgr_name,
        @RequestParam(name = "userid",defaultValue = "") String userid,
        @RequestParam(name = "cd",defaultValue = "") String cd,
        @RequestParam(name = "md",defaultValue = "") String md) {
         
        MPJLambdaWrapper<Greenery> wrapper = new MPJLambdaWrapper<Greenery>();
       
        
        wrapper.selectAll(Greenery.class)
            .select(Greenerycategory::getVnzgc_name)
            .leftJoin(Greenerycategory.class, Greenerycategory::getId, Greenery::getGr_categoryid)
            .select(Greeneryarea::getGa_name,Greeneryarea::getGa_location,Greeneryarea::getGa_remark)
            .leftJoin(Greeneryarea.class, Greeneryarea::getId, Greenery::getGr_areaid)
            .select(User::getUser_name, User::getAvatar)
            .selectAs(User::getUser_name, "username")
            .selectAs(User::getAvatar, "useravatar")
            .leftJoin(User.class, User::getId, Greenery::getUserid);

        wrapper.orderByDesc(Greenery::getId);
        if ( !id.isEmpty() ) wrapper.eq(Greenery::getId,id);
        
        if ( !gr_categoryid.isEmpty() ) wrapper.eq(Greenery::getGr_categoryid,gr_categoryid); 
        if ( !gr_areaid.isEmpty() ) wrapper.eq(Greenery::getGr_areaid,gr_areaid); 
        if ( !gr_scientificname.isEmpty() ) wrapper.like(Greenery::getGr_scientificname,gr_scientificname);
        if ( !gr_family.isEmpty() ) wrapper.like(Greenery::getGr_family,gr_family);
        if ( !gr_temperature.isEmpty() ) wrapper.like(Greenery::getGr_temperature,gr_temperature);
        if ( !gr_light.isEmpty() ) wrapper.like(Greenery::getGr_light,gr_light);
        if ( !gr_watering.isEmpty() ) wrapper.like(Greenery::getGr_watering,gr_watering);
        if ( !gr_difficulty.isEmpty() ) wrapper.eq(Greenery::getGr_difficulty,gr_difficulty); 
        if ( !gr_latitude.isEmpty() ) wrapper.like(Greenery::getGr_latitude,gr_latitude);
        if ( !gr_longitude.isEmpty() ) wrapper.like(Greenery::getGr_longitude,gr_longitude);
        if ( !gr_status.isEmpty() ) wrapper.eq(Greenery::getGr_status,gr_status); 
        if ( !smpgr_name.isEmpty() ) wrapper.like(Greenery::getSmpgr_name,smpgr_name);
        if ( !userid.isEmpty() ) wrapper.eq(Greenery::getUserid,userid);
        if ( !cd.isEmpty() ) wrapper.ge(Greenery::getCd, cd);

        if ( !md.isEmpty() ) wrapper.ge(Greenery::getMd, md);
        if (GreeneryManagerScopeUtil.isGreeneryManager(request)) {
            List<Integer> greeneryIds = GreeneryManagerScopeUtil.getManagedGreeneryIds(
                request,
                greenerymanagerMapper,
                maintenanceplanMapper
            );
            if (greeneryIds.isEmpty()) {
                wrapper.eq(Greenery::getId, -1);
            } else {
                wrapper.in(Greenery::getId, greeneryIds);
            }
        }


        wrapper.last("LIMIT 1");
        List< GreeneryDto> resultList = greeneryMapper.selectJoinList( GreeneryDto.class, wrapper);
        
        if (resultList != null && !resultList.isEmpty()) {
            return resultList.get(0);
        } else {
           
            return null;
        }
        
    }

    
}
    
    
