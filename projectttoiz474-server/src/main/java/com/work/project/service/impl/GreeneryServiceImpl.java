package com.work.project.service.impl;
import com.github.yulichang.base.MPJBaseServiceImpl;
import com.work.project.bean.Greenery;
import com.work.project.mapper.GreeneryMapper;
import com.work.project.service.GreeneryService;

// 将实现类注入到容器中
@org.springframework.stereotype.Service
public class GreeneryServiceImpl extends MPJBaseServiceImpl<GreeneryMapper,Greenery> implements GreeneryService {


}