package com.work.project.controller;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.yulichang.wrapper.MPJLambdaWrapper;

import com.work.project.bean.User;
import com.work.project.bean.Greenerymanager;
import com.work.project.dto.GreenerymanagerDto;
import com.work.project.mapper.GreenerymanagerMapper;
import com.work.project.response.GetResponse;
import com.work.project.service.GreenerymanagerService;
import com.work.project.util.GreeneryManagerScopeUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.work.project.response.RetJson;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import com.work.project.mapper.UserMapper;
import com.work.project.service.UserService;


//@ResponseBody /* 此注解表示该类下的所有方法返回的数据都是直接写给浏览器的，而不是跳转页面 */
//@Controller
// 快速日志打印
@Slf4j
@RestController /* == @ResponseBody 和 @Controller */
@RequestMapping("/greenerymanager")
public class GreenerymanagerController {

    
    @Autowired
    UserService userService;
    @javax.annotation.Resource
    private UserMapper userMapper;
    
    @Autowired
    GreenerymanagerService greenerymanagerService;
    @javax.annotation.Resource
    private GreenerymanagerMapper greenerymanagerMapper;
    
    @RequestMapping("/store")
    public RetJson createGreenerymanager(HttpServletRequest request, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

        
    User user = new User();
    user.setUser_name(jsonObject.getString("vfzgm_nick"));
    user.setPhone(jsonObject.getString("qeagm_phone"));
    user.setAvatar(jsonObject.getString("gm_avatar"));

    
    user.setSex(1);
    user.setRole_id(4);
    
    user.setStatus(1);
    user.setIs_super(0);
    
    // 优先使用传入的密码，如果没有则使用默认密码"123456"
    String providedPassword = jsonObject.getString("password");
    if (providedPassword == null || providedPassword.trim().isEmpty()) {
        providedPassword = "123456";
    }
    
    // 加密密码
    BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    String encryptedPassword = passwordEncoder.encode(providedPassword);
    user.setPassword(encryptedPassword);
    userService.save(user);
    Integer firstUserId = user.getId();
    if (firstUserId == null) {
        return new RetJson<>(1, "创建关联账号失败", null);
    }

    
    

        String gm_avatar = jsonObject.getString("gm_avatar");
        String gm_department = jsonObject.getString("gm_department");
        String gm_remark = jsonObject.getString("gm_remark");
        Integer uid = firstUserId;
        String vfzgm_nick = jsonObject.getString("vfzgm_nick");
        String qeagm_phone = jsonObject.getString("qeagm_phone");
        Integer userid = GreeneryManagerScopeUtil.getCurrentUserId(request);
        
    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String cd = now.format(formatter);

    ;
        String md = jsonObject.getString("md");


        Greenerymanager greenerymanager = new Greenerymanager();
        greenerymanager.setGm_avatar(gm_avatar);
        greenerymanager.setGm_department(gm_department);
        greenerymanager.setGm_remark(gm_remark);
        greenerymanager.setUid(uid);
        greenerymanager.setVfzgm_nick(vfzgm_nick);
        greenerymanager.setQeagm_phone(qeagm_phone);
        greenerymanager.setUserid(userid);
        greenerymanager.setCd(cd);
        greenerymanager.setMd(md);

        greenerymanagerService.save(greenerymanager);
        return new RetJson<>(0, "success", greenerymanager);
    }
    
    @RequestMapping("/destroy")
    public RetJson removeGreenerymanagerById (HttpServletRequest request, @RequestParam("id") Integer id){
        Greenerymanager existing = greenerymanagerService.getById(id);
        if (existing == null) {
            return new RetJson<>(1, "记录不存在", false);
        }

        if (GreeneryManagerScopeUtil.isGreeneryManager(request)) {
            Integer currentUserId = GreeneryManagerScopeUtil.getCurrentUserId(request);
            if (currentUserId == null || existing.getUid() == null || !existing.getUid().equals(currentUserId)) {
                return new RetJson<>(1, "无权删除该绿化管理员", false);
            }
        }

        boolean isDeleted = greenerymanagerService.removeById(id);
        if (isDeleted && existing.getUid() != null) {
            userMapper.deleteById(existing.getUid());
        }
        return new RetJson<>(0, "success", isDeleted);
    }

    
    /**
     * 清空所有记录
     * @param request HTTP请求
     * @return 操作结果
     */
    @RequestMapping("/clear")
    public RetJson clearGreenerymanager(HttpServletRequest request) {
        try {
            MPJLambdaWrapper<Greenerymanager> wrapper = new MPJLambdaWrapper<Greenerymanager>();
       
        
            
            // 执行删除操作
            boolean isDeleted = greenerymanagerService.remove(wrapper);
            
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
    public RetJson updateGreenerymanagerById(HttpServletRequest request, @RequestParam("id") Integer id, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));
        Greenerymanager existing = greenerymanagerService.getById(id);
        if (existing == null) {
            return new RetJson<>(1, "记录不存在", null);
        }

        if (GreeneryManagerScopeUtil.isGreeneryManager(request)) {
            Integer currentUserId = GreeneryManagerScopeUtil.getCurrentUserId(request);
            if (currentUserId == null || existing.getUid() == null || !existing.getUid().equals(currentUserId)) {
                return new RetJson<>(1, "无权修改该绿化管理员", null);
            }
        }

        String gm_avatar = jsonObject.getString("gm_avatar");
        String gm_department = jsonObject.getString("gm_department");
        String gm_remark = jsonObject.getString("gm_remark");
        Integer uid = jsonObject.getInteger("uid");
        String vfzgm_nick = jsonObject.getString("vfzgm_nick");
        String qeagm_phone = jsonObject.getString("qeagm_phone");
        
        String cd = jsonObject.getString("cd");
        
    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String md = now.format(formatter);

    ;

        if (uid == null) {
            uid = existing.getUid();
        }
        if (cd == null || cd.trim().isEmpty()) {
            cd = existing.getCd();
        }

        Greenerymanager greenerymanager = new Greenerymanager();
        greenerymanager.setGm_avatar(gm_avatar);
        greenerymanager.setGm_department(gm_department);
        greenerymanager.setGm_remark(gm_remark);
        greenerymanager.setUid(uid);
        greenerymanager.setVfzgm_nick(vfzgm_nick);
        greenerymanager.setQeagm_phone(qeagm_phone);
        greenerymanager.setUserid(existing.getUserid());
        greenerymanager.setCd(cd);
        greenerymanager.setMd(md);

        UpdateWrapper<Greenerymanager> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id",id);
        boolean isUpdate = greenerymanagerService.update(greenerymanager,updateWrapper);

        if (isUpdate && uid != null) {
            User linkedUser = new User();
            linkedUser.setId(uid);
            linkedUser.setUser_name(vfzgm_nick);
            linkedUser.setPhone(qeagm_phone);
            linkedUser.setAvatar(gm_avatar);
            userMapper.updateById(linkedUser);
        }
        return new RetJson<>(0, "success", greenerymanager);
    }

    @RequestMapping("/index")
    public RetJson  getGreenerymanager(HttpServletRequest request,
        @RequestParam(name = "pg", defaultValue = "1") String pg,
        @RequestParam(name = "limit", defaultValue = "10") String limit, 
    
        @RequestParam(name = "gm_department",defaultValue = "") String gm_department,
        @RequestParam(name = "uid",defaultValue = "") String uid,
        @RequestParam(name = "vfzgm_nick",defaultValue = "") String vfzgm_nick,
        @RequestParam(name = "qeagm_phone",defaultValue = "") String qeagm_phone,
        @RequestParam(name = "userid",defaultValue = "") String userid,
        @RequestParam(name = "cd",defaultValue = "") String cd,
        @RequestParam(name = "md",defaultValue = "") String md) {
        
        MPJLambdaWrapper<Greenerymanager> wrapper = new MPJLambdaWrapper<Greenerymanager>();
       
        wrapper.selectAll(Greenerymanager.class)
            .select(User::getUser_name, User::getAvatar)
            .selectAs(User::getUser_name, "username")
            .selectAs(User::getAvatar, "useravatar")
            .leftJoin(User.class, User::getId, Greenerymanager::getUid);


        wrapper.orderByDesc(Greenerymanager::getId);

        
        if ( !gm_department.isEmpty() ) wrapper.like(Greenerymanager::getGm_department,gm_department);
        if ( !uid.isEmpty() ) wrapper.eq(Greenerymanager::getUid,uid);
        if ( !vfzgm_nick.isEmpty() ) wrapper.like(Greenerymanager::getVfzgm_nick,vfzgm_nick);
        if ( !qeagm_phone.isEmpty() ) wrapper.like(Greenerymanager::getQeagm_phone,qeagm_phone);
        if ( !userid.isEmpty() ) wrapper.eq(Greenerymanager::getUserid,userid);
        if ( !cd.isEmpty() ) wrapper.ge(Greenerymanager::getCd, cd);

        if ( !md.isEmpty() ) wrapper.ge(Greenerymanager::getMd, md);
        if (GreeneryManagerScopeUtil.isGreeneryManager(request)) {
            Integer currentUserId = GreeneryManagerScopeUtil.getCurrentUserId(request);
            if (currentUserId != null) {
                wrapper.eq(Greenerymanager::getUid, currentUserId);
            }
        }

        
        IPage<GreenerymanagerDto> pageParam = greenerymanagerMapper.selectJoinPage(
        new Page<GreenerymanagerDto>(Long.parseLong(pg), Long.parseLong(limit)),
        GreenerymanagerDto.class,
        wrapper);
        List<GreenerymanagerDto> records = pageParam.getRecords();//数据list集合
        long total = pageParam.getTotal();//获取总记录数
        long getCurrent = pageParam.getCurrent();
        // 分页查询 end
        GetResponse result = new GetResponse(getCurrent,  total,records);
        return new RetJson<>(0, "success", result);
    
    }

    
    @RequestMapping("/show")
    public  Greenerymanager getGreenerymanagerById(HttpServletRequest request , @RequestParam(name = "id", defaultValue = "1") String id,
        @RequestParam(name = "pg", defaultValue = "1") String pg,
        @RequestParam(name = "limit", defaultValue = "10") String limit, 
    
        @RequestParam(name = "gm_department",defaultValue = "") String gm_department,
        @RequestParam(name = "uid",defaultValue = "") String uid,
        @RequestParam(name = "vfzgm_nick",defaultValue = "") String vfzgm_nick,
        @RequestParam(name = "qeagm_phone",defaultValue = "") String qeagm_phone,
        @RequestParam(name = "userid",defaultValue = "") String userid,
        @RequestParam(name = "cd",defaultValue = "") String cd,
        @RequestParam(name = "md",defaultValue = "") String md) {
         
        MPJLambdaWrapper<Greenerymanager> wrapper = new MPJLambdaWrapper<Greenerymanager>();
       
        wrapper.selectAll(Greenerymanager.class)
            .select(User::getUser_name, User::getAvatar)
            .selectAs(User::getUser_name, "username")
            .selectAs(User::getAvatar, "useravatar")
            .leftJoin(User.class, User::getId, Greenerymanager::getUid);

        wrapper.orderByDesc(Greenerymanager::getId);
        if ( !id.isEmpty() ) wrapper.eq(Greenerymanager::getId,id);
        
        if ( !gm_department.isEmpty() ) wrapper.like(Greenerymanager::getGm_department,gm_department);
        if ( !uid.isEmpty() ) wrapper.eq(Greenerymanager::getUid,uid);
        if ( !vfzgm_nick.isEmpty() ) wrapper.like(Greenerymanager::getVfzgm_nick,vfzgm_nick);
        if ( !qeagm_phone.isEmpty() ) wrapper.like(Greenerymanager::getQeagm_phone,qeagm_phone);
        if ( !userid.isEmpty() ) wrapper.eq(Greenerymanager::getUserid,userid);
        if ( !cd.isEmpty() ) wrapper.ge(Greenerymanager::getCd, cd);

        if ( !md.isEmpty() ) wrapper.ge(Greenerymanager::getMd, md);
        if (GreeneryManagerScopeUtil.isGreeneryManager(request)) {
            Integer currentUserId = GreeneryManagerScopeUtil.getCurrentUserId(request);
            if (currentUserId != null) {
                wrapper.eq(Greenerymanager::getUid, currentUserId);
            }
        }


        wrapper.last("LIMIT 1");
        List< Greenerymanager> resultList = greenerymanagerMapper.selectJoinList( Greenerymanager.class, wrapper);
        
        if (resultList != null && !resultList.isEmpty()) {
            return resultList.get(0);
        } else {
           
            return null;
        }
        
    }

    
}
    
    
