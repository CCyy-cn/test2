package com.work.project.util;

import com.github.yulichang.wrapper.MPJLambdaWrapper;
import com.work.project.bean.Greenerymanager;
import com.work.project.bean.Maintenanceplan;
import com.work.project.mapper.GreenerymanagerMapper;
import com.work.project.mapper.MaintenanceplanMapper;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class GreeneryManagerScopeUtil {

    private GreeneryManagerScopeUtil() {
    }

    public static Integer getCurrentUserId(HttpServletRequest request) {
        Object userId = request.getAttribute("user_id");
        if (userId instanceof Integer) {
            return (Integer) userId;
        }
        if (userId instanceof Number) {
            return ((Number) userId).intValue();
        }
        if (userId instanceof String) {
            try {
                return Integer.parseInt((String) userId);
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
        return null;
    }

    public static Integer getCurrentRoleId(HttpServletRequest request) {
        Object roleId = request.getAttribute("role_id");
        if (roleId instanceof Integer) {
            return (Integer) roleId;
        }
        if (roleId instanceof Number) {
            return ((Number) roleId).intValue();
        }
        if (roleId instanceof String) {
            try {
                return Integer.parseInt((String) roleId);
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
        return null;
    }

    public static boolean isGreeneryManager(HttpServletRequest request) {
        Integer roleId = getCurrentRoleId(request);
        return roleId != null && roleId == 4;
    }

    public static Integer getCurrentManagerId(HttpServletRequest request, GreenerymanagerMapper greenerymanagerMapper) {
        Integer currentUserId = getCurrentUserId(request);
        if (currentUserId == null || greenerymanagerMapper == null) {
            return null;
        }

        MPJLambdaWrapper<Greenerymanager> wrapper = new MPJLambdaWrapper<Greenerymanager>();
        wrapper.selectAll(Greenerymanager.class);
        wrapper.eq(Greenerymanager::getUid, currentUserId);
        wrapper.orderByDesc(Greenerymanager::getId);
        wrapper.last("LIMIT 1");

        List<Greenerymanager> resultList = greenerymanagerMapper.selectJoinList(Greenerymanager.class, wrapper);
        if (resultList == null || resultList.isEmpty()) {
            return null;
        }
        return resultList.get(0).getId();
    }

    public static List<Integer> getManagedGreeneryIds(HttpServletRequest request,
                                                      GreenerymanagerMapper greenerymanagerMapper,
                                                      MaintenanceplanMapper maintenanceplanMapper) {
        Integer currentManagerId = getCurrentManagerId(request, greenerymanagerMapper);
        if (currentManagerId == null || maintenanceplanMapper == null) {
            return new ArrayList<>();
        }

        MPJLambdaWrapper<Maintenanceplan> wrapper = new MPJLambdaWrapper<Maintenanceplan>();
        wrapper.select(Maintenanceplan::getMp_greeneryid);
        wrapper.eq(Maintenanceplan::getMp_managerid, currentManagerId);

        List<Maintenanceplan> planList = maintenanceplanMapper.selectJoinList(Maintenanceplan.class, wrapper);
        if (planList == null || planList.isEmpty()) {
            return new ArrayList<>();
        }

        Set<Integer> greeneryIds = new LinkedHashSet<>();
        for (Maintenanceplan plan : planList) {
            if (plan != null && plan.getMp_greeneryid() != null) {
                greeneryIds.add(plan.getMp_greeneryid());
            }
        }
        return new ArrayList<>(greeneryIds);
    }
}
