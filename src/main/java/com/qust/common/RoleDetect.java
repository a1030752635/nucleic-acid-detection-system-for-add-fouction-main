package com.qust.common;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.qust.pojo.ShouldCheck;
import com.qust.util.DateUtils;

/**
 * 角色判断
 **/
public class RoleDetect {
    
    /**
     * 超级管理员
     */
    public static final String ADMINISTRATOR  = "超级管理员";

    /**
     * 研究生专班
     */
    public static final String POSTGRADUATE  = "研究生专班";

    /**
     * 本专科生
     */
    public static final String UNDERGRADUATE  = "本专科生专班";

    /**
     * 教职工专班
     */
    public static final String STAFF = "教职工专班";
    
    /**
     * 高暴露
     */
    public static final String HIGH_EXPOSURE = "高暴露专班";
    
    /**
     * 进行查询时身份统一判断
     * @param department 部门
     * @param type 查询类型 [today | batch | history]
     * @param startTime 开始日期
     * @param endTime 结束日期
     */
    public static QueryWrapper roleDetect(QueryWrapper queryWrapper, String department, String type, String startTime, String endTime) {

        // 不同情况下的查询逻辑
        if("today".equals(type)){
            queryWrapper.eq("atime", startTime);
        }else if("batch".equals(type)){
            queryWrapper.between("mtime", startTime, endTime);
        }else{
            queryWrapper.between("atime", startTime, endTime);
        }
        // 不用角色的权限设置
        if(ADMINISTRATOR.equals(department)){
        
        }else if(POSTGRADUATE.equals(department)){
            queryWrapper.eq("identity", "研究生");
        }else if(STAFF.equals(department)){
            queryWrapper.eq("identity", "教职工");
        }else if(UNDERGRADUATE.equals(department)){
            queryWrapper.eq("identity", "本专科生");
        }else if(HIGH_EXPOSURE.equals(department)){
            queryWrapper.eq("identity", "高暴露");
        }else{

            queryWrapper.eq("department", department);

            if("history".equals(type)){
                // 其他部门批量查询时不能进行使用今日的数据
                if(DateUtils.isIn24Hours(endTime)){
                    return null;
                }
            }
        }
        return queryWrapper;
    }

    public static UpdateWrapper<ShouldCheck> roleDetect(UpdateWrapper<ShouldCheck> updateWrapper, String department){
        // 不用角色的权限设置
        if(ADMINISTRATOR.equals(department)){
        
        }else if(POSTGRADUATE.equals(department)){
            updateWrapper.eq("identity", "研究生");
        }else if(STAFF.equals(department)){
            updateWrapper.eq("identity", "教职工");
        }else if(UNDERGRADUATE.equals(department)){
            updateWrapper.eq("identity", "本专科生");
        }else if(HIGH_EXPOSURE.equals(department)){
            updateWrapper.eq("identity", "高暴露");
        }else{
            updateWrapper.eq("department", department);
        }
        return updateWrapper;
    }
    
    /**
     * 判断是否为管理员
     */
    public static Boolean isAdmin(String department) {
        return ADMINISTRATOR.equals(department) || POSTGRADUATE.equals(department) || STAFF.equals(department) || UNDERGRADUATE.equals(department) || HIGH_EXPOSURE.equals(department);
    }

//    /**
//    * 判断是否在规定的操作时间内
//    */
//    public static boolean isWorkTime(RealCheckService realCheckService){
//        QueryWrapper<RealCheck> queryWrapper = new QueryWrapper<>();
//        queryWrapper.select("Max(id), atime").last("LIMIT 1").groupBy("id");
//        Map<String, Object> maps = realCheckService.getMap(queryWrapper);
//
//        if(maps == null) return false;
//
//        // 最后一次上传实检数据的时间
//        java.sql.Date uploldDate = (java.sql.Date)maps.get("atime");
//
//        // 获取上传时间的后一天的零点零分
//        Calendar calendar = Calendar.getInstance();
//        calendar.setTime(uploldDate);
//        calendar.set(Calendar.DATE, calendar.get(Calendar.DATE) + 1);
//
//        // 在第二天零点之后为工作时间
//        return new java.util.Date().after(calendar.getTime());
//    }

}
