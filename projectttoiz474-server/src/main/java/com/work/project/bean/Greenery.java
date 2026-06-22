package com.work.project.bean;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.stereotype.Component;
import java.util.Date;
// lombok 的注解 用于帮我们生成类的 toString 方法
@ToString
// lombok 的注解 用于帮我们生成已有属性的getter setter 方法
@Data
// lombok 的注解 用于生成全参构造器
@AllArgsConstructor
// lombok 的注解 用于生成无参构造器
@NoArgsConstructor
// 实现bean的注入
@Component
@TableName("`greenery`")
public class Greenery {
    // bean 里面的所有属性对应数据库里面的字段
    
    @TableId(value = "id",type = IdType.AUTO)
    private Integer id;
    private Integer gr_categoryid;
    private Integer gr_areaid;
    private String gr_scientificname;
    private String gr_family;
    private String gr_characteristic;
    private String gr_habitat;
    private String gr_value;
    private String gr_temperature;
    private String gr_light;
    private String gr_watering;
    private Integer gr_difficulty;
    private String gr_imgs;
    private String gr_latitude;
    private String gr_longitude;
    private Integer gr_status;
    private String smpgr_name;
    private String umngr_cover;
    private Integer userid;
    private String cd;
    private String md;
}
