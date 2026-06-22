package com.work.project.controller;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import com.work.project.bean.Greenery;
import com.work.project.bean.User;
import com.work.project.bean.Browsehistory;
import com.work.project.dto.BrowsehistoryDto;
import com.work.project.mapper.BrowsehistoryMapper;
import com.work.project.response.GetResponse;
import com.work.project.service.BrowsehistoryService;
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
@RequestMapping("/browsehistory")
public class BrowsehistoryController {

    
    @Autowired
    BrowsehistoryService browsehistoryService;
    @javax.annotation.Resource
    private BrowsehistoryMapper browsehistoryMapper;
    
    @RequestMapping("/store")
    public RetJson createBrowsehistory(HttpServletRequest request, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

        

                Integer bh_greeneryid = jsonObject.getInteger("bh_greeneryid");
        Integer userid = (Integer) request.getAttribute("user_id");
        
    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String cd = now.format(formatter);

    ;
        String md = jsonObject.getString("md");


        Browsehistory browsehistory = new Browsehistory();
        browsehistory.setBh_greeneryid(bh_greeneryid);
        browsehistory.setUserid(userid);
        browsehistory.setCd(cd);
        browsehistory.setMd(md);

        browsehistoryService.save(browsehistory);
        return new RetJson<>(0, "success", browsehistory);
    }
    
    @RequestMapping("/destroy")
    public RetJson removeBrowsehistoryById (HttpServletRequest request, @RequestParam("id") Integer id){
        MPJLambdaWrapper<Browsehistory> wrapper = new MPJLambdaWrapper<Browsehistory>();
       
        
        wrapper.eq("id",id);
        boolean isDeleted = browsehistoryService.remove(wrapper);
        return new RetJson<>(0, "success", isDeleted);
    }

    
    /**
     * 清空所有记录
     * @param request HTTP请求
     * @return 操作结果
     */
    @RequestMapping("/clear")
    public RetJson clearBrowsehistory(HttpServletRequest request) {
        try {
            MPJLambdaWrapper<Browsehistory> wrapper = new MPJLambdaWrapper<Browsehistory>();
       
        
            
            // 执行删除操作
            boolean isDeleted = browsehistoryService.remove(wrapper);
            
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
    public RetJson updateBrowsehistoryById(HttpServletRequest request, @RequestParam("id") Integer id, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

                Integer bh_greeneryid = jsonObject.getInteger("bh_greeneryid");
        
        String cd = jsonObject.getString("cd");
        
    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String md = now.format(formatter);

    ;

        Browsehistory browsehistory = new Browsehistory();
        browsehistory.setBh_greeneryid(bh_greeneryid);
        
        browsehistory.setCd(cd);
        browsehistory.setMd(md);

        UpdateWrapper<Browsehistory> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id",id);
        boolean isUpdate = browsehistoryService.update(browsehistory,updateWrapper);
        return new RetJson<>(0, "success", browsehistory);
    }

    @RequestMapping("/index")
    public RetJson  getBrowsehistory(HttpServletRequest request,
        @RequestParam(name = "pg", defaultValue = "1") String pg,
        @RequestParam(name = "limit", defaultValue = "10") String limit, 
    
        @RequestParam(name = "bh_greeneryid",defaultValue = "") String bh_greeneryid,
        @RequestParam(name = "userid",defaultValue = "") String userid,
        @RequestParam(name = "cd",defaultValue = "") String cd,
        @RequestParam(name = "md",defaultValue = "") String md) {
        
        MPJLambdaWrapper<Browsehistory> wrapper = new MPJLambdaWrapper<Browsehistory>();
       
        
        wrapper.selectAll(Browsehistory.class)
            .select(Greenery::getSmpgr_name,Greenery::getUmngr_cover)
            .leftJoin(Greenery.class, Greenery::getId, Browsehistory::getBh_greeneryid)
            .select(User::getUser_name, User::getAvatar)
            .selectAs(User::getUser_name, "username")
            .selectAs(User::getAvatar, "useravatar")
            .leftJoin(User.class, User::getId, Browsehistory::getUserid);


        wrapper.orderByDesc(Browsehistory::getId);

        
        if ( !bh_greeneryid.isEmpty() ) wrapper.eq(Browsehistory::getBh_greeneryid,bh_greeneryid); 
        if ( !userid.isEmpty() ) wrapper.eq(Browsehistory::getUserid,userid);
        if ( !cd.isEmpty() ) wrapper.ge(Browsehistory::getCd, cd);

        if ( !md.isEmpty() ) wrapper.ge(Browsehistory::getMd, md);

        
        IPage<BrowsehistoryDto> pageParam = browsehistoryMapper.selectJoinPage(
        new Page<BrowsehistoryDto>(Long.parseLong(pg), Long.parseLong(limit)),
        BrowsehistoryDto.class,
        wrapper);
        List<BrowsehistoryDto> records = pageParam.getRecords();//数据list集合
        long total = pageParam.getTotal();//获取总记录数
        long getCurrent = pageParam.getCurrent();
        // 分页查询 end
        GetResponse result = new GetResponse(getCurrent,  total,records);
        return new RetJson<>(0, "success", result);
    
    }

    
    @RequestMapping("/show")
    public  BrowsehistoryDto getBrowsehistoryById(HttpServletRequest request , @RequestParam(name = "id", defaultValue = "1") String id,
        @RequestParam(name = "pg", defaultValue = "1") String pg,
        @RequestParam(name = "limit", defaultValue = "10") String limit, 
    
        @RequestParam(name = "bh_greeneryid",defaultValue = "") String bh_greeneryid,
        @RequestParam(name = "userid",defaultValue = "") String userid,
        @RequestParam(name = "cd",defaultValue = "") String cd,
        @RequestParam(name = "md",defaultValue = "") String md) {
         
        MPJLambdaWrapper<Browsehistory> wrapper = new MPJLambdaWrapper<Browsehistory>();
       
        
        wrapper.selectAll(Browsehistory.class)
            .select(Greenery::getSmpgr_name,Greenery::getUmngr_cover)
            .leftJoin(Greenery.class, Greenery::getId, Browsehistory::getBh_greeneryid)
            .select(User::getUser_name, User::getAvatar)
            .selectAs(User::getUser_name, "username")
            .selectAs(User::getAvatar, "useravatar")
            .leftJoin(User.class, User::getId, Browsehistory::getUserid);

        wrapper.orderByDesc(Browsehistory::getId);
        if ( !id.isEmpty() ) wrapper.eq(Browsehistory::getId,id);
        
        if ( !bh_greeneryid.isEmpty() ) wrapper.eq(Browsehistory::getBh_greeneryid,bh_greeneryid); 
        if ( !userid.isEmpty() ) wrapper.eq(Browsehistory::getUserid,userid);
        if ( !cd.isEmpty() ) wrapper.ge(Browsehistory::getCd, cd);

        if ( !md.isEmpty() ) wrapper.ge(Browsehistory::getMd, md);


        wrapper.last("LIMIT 1");
        List< BrowsehistoryDto> resultList = browsehistoryMapper.selectJoinList( BrowsehistoryDto.class, wrapper);
        
        if (resultList != null && !resultList.isEmpty()) {
            return resultList.get(0);
        } else {
           
            return null;
        }
        
    }

    
}
    
    