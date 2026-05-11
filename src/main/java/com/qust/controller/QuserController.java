package com.qust.controller;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.qust.common.BizCodeEnum;
import com.qust.common.ResponseResult;
import com.qust.common.RoleDetect;
import com.qust.pojo.Quser;
import com.qust.pojo.ShouldCheck;
import com.qust.pojo.vo.LineVo;
import com.qust.service.QuserService;
import com.qust.service.ShouldCheckService;
import com.qust.util.DateUtils;
import com.qust.util.MD5Util;
import com.qust.util.ThreadLocalUtil;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.io.UnsupportedEncodingException;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * @program: SpringBoot-Easyexcel
 * @ClassName: QuserController
 * @description: 用户的表示层
 * @description: TODO
 * @author: coolSeason
 * @create: 2022-05-04 22:17
 * @Version: 1.0
 **/

@RestController
public class QuserController {

    @Resource
    QuserService quserService;

    @Resource
    ShouldCheckService shouldCheckService;

    /**
     * 用户登录
     *
     * @param user 用户信息
     */
    @PostMapping("/user/login")
    public ResponseResult<Quser> login(@RequestBody Quser user) throws UnsupportedEncodingException {
        QueryWrapper<Quser> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", user.getUsername())
                .eq("password", MD5Util.getMD5(user.getPassword()));
        queryWrapper.last("limit 1");
        Quser quser = quserService.getOne(queryWrapper);
        if (quser == null) {
            return new ResponseResult<>(BizCodeEnum.REQUEST_ERROR);
        } else {
            return new ResponseResult<>(BizCodeEnum.SUCCEED, quser);
        }
    }

    /**
     * 超级管理员重置密码
     *
     * @param user
     * @return
     * @throws UnsupportedEncodingException
     */
    @PostMapping("/user/resetpassword")
    public ResponseResult resetpassword(@RequestBody Quser user) {
        String department = ThreadLocalUtil.get("department");
        if ("超级管理员".equals(department)) {
            UpdateWrapper<Quser> updateWrapper = new UpdateWrapper<>();
            updateWrapper.eq("username", user.getUsername()).set("password", MD5Util.getMD5(user.getPassword()));
            boolean update = quserService.update(null, updateWrapper);
            if (!update) {
                return new ResponseResult<>(BizCodeEnum.REQUEST_ERROR);
            } else {
                return new ResponseResult<>(BizCodeEnum.SUCCEED);
            }
        } else {
            return new ResponseResult(BizCodeEnum.PRIVILEGE_ERROR);
        }

    }

    /**
     * 分组获取当日已上传部门的数据
     */
    @GetMapping("/getCollegeSubmittedData")
    public ResponseResult<List<Map<String, Object>>> getCollegeSubmittedData() {
        String department = ThreadLocalUtil.get("department");
        // 不同身份不同的信息获取，学院只能获取自己学院的信息
        QueryWrapper<ShouldCheck> queryWrapper = RoleDetect.roleDetect(new QueryWrapper<>(), department, "today", DateUtils.getPastDateStr(1), null);

        if (queryWrapper == null) {
            return new ResponseResult<>(BizCodeEnum.PRIVILEGE_ERROR);
        }

        if (RoleDetect.isAdmin(department)) {
            queryWrapper.select("department, DATE_FORMAT(mtime, '%Y-%m-%d %H:%i:%s') AS atime, identity, COUNT(identity) AS identityNum")
                    .groupBy("department")
                    .groupBy("identity");
        } else {
            queryWrapper.select("department, DATE_FORMAT(mtime, '%Y-%m-%d %H:%i:%s') AS atime, identity, COUNT(identity) AS identityNum")
                    .eq("department", department)
                    .groupBy("identity");
        }
        List<Map<String, Object>> mapList = shouldCheckService.listMaps(queryWrapper);

        if (mapList.size() > 0) {
            return new ResponseResult<List<Map<String, Object>>>(BizCodeEnum.SUCCEED, mapList);
        } else {
            return new ResponseResult<>(BizCodeEnum.EMPTY_DATA);
        }
    }

    /**
     * 获取昨日的应检数目、实检数目、应检未检数据
     */
    @GetMapping("/getThreeValue")
    public ResponseResult<List<Map<String, Object>>> getThreeValue() {

        QueryWrapper<ShouldCheck> queryWrapper = RoleDetect.roleDetect(new QueryWrapper<>(), ThreadLocalUtil.get("department"), "today", DateUtils.getPastDateStr(1), null);

        if (queryWrapper == null) {
            return new ResponseResult<>(BizCodeEnum.PRIVILEGE_ERROR);
        }

        // 进行当日不同状态值的划分
        queryWrapper.select("status, atime, COUNT(1) as statusNum").groupBy("status");
        List<Map<String, Object>> mapList = shouldCheckService.listMaps(queryWrapper);

        String date = DateUtils.getPastDateStr(1);

        List<Map<String, Object>> list = new ArrayList<Map<String, Object>>(3) {{
            add(new HashMap<String, Object>() {{
                put("status", "应检");
                put("atime", date);
                put("statusNum", 0L);
            }});
            add(new HashMap<String, Object>() {{
                put("status", "已检");
                put("atime", date);
                put("statusNum", 0L);
            }});
            add(new HashMap<String, Object>() {{
                put("status", "未检");
                put("atime", date);
                put("statusNum", 0L);
            }});
        }};

        for (Map<String, Object> m1 : mapList) {
            if (m1.get("status").equals("已检")) {
                list.set(1, m1);
            } else if (m1.get("status").equals("未检")) {
                list.set(2, m1);
            }
        }

        list.get(0).put("statusNum", (long) list.get(1).get("statusNum") + (long) list.get(2).get("statusNum"));

        return new ResponseResult<List<Map<String, Object>>>(BizCodeEnum.SUCCEED, list);
    }

//    /**
//     * 获取一周的统计数据 (应检、实检、应检未检)
//     */
//    @GetMapping("/getWeekStatistics22222222")
//    public ResponseResult<JSONArray> getWeekStatistics2222() {
//
//        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
//
//        Calendar calendar = Calendar.getInstance();
//        calendar.set(Calendar.HOUR, 0);
//        calendar.set(Calendar.MINUTE, 0);
//        calendar.set(Calendar.SECOND, 0);
//
//        String end = sdf.format(calendar.getTime());
//        calendar.add(Calendar.DATE, -6);
//        String start = sdf.format(calendar.getTime());
//
//        QueryWrapper<ShouldCheck> queryWrapper = RoleDetect.roleDetect(new QueryWrapper<>(), ThreadLocalUtil.get("department"), "week", start, end);
//
//        if (queryWrapper == null) {
//            return new ResponseResult<>(BizCodeEnum.PRIVILEGE_ERROR);
//        }
//
//        queryWrapper.select("atime, status, COUNT(1) AS statusNum").groupBy("atime").groupBy("status");
//
//        List<Map<String, Object>> m = shouldCheckService.listMaps(queryWrapper);
//
//        JSONArray response = new JSONArray();
//
//        for (int i = 0; i < 7; i++) {
//            String date = new java.sql.Date(calendar.getTimeInMillis()).toString();
//            JSONObject item = new JSONObject();
//            // 填充默认值
//            item.put("atime", date);
//            item.put("realCheck", 0);
//            item.put("noCheck", 0);
//
//            for (Map<String, Object> map : m) {
//                if (date.equals(map.get("atime").toString())) {
//                    if (map.get("status").equals("已检")) {
//                        item.put("realCheck", map.getOrDefault("statusNum", 0));
//                    } else if (map.get("status").equals("未检")) {
//                        item.put("noCheck", map.getOrDefault("statusNum", 0));
//                    }
//                    break;
//                }
//            }
//
//            item.put("shouldCheck", item.getInteger("realCheck") + item.getInteger("noCheck"));
//
//            calendar.add(Calendar.DATE, 1);
//            response.add(item);
//        }
//        return new ResponseResult<JSONArray>(BizCodeEnum.SUCCEED, response);
//    }

    /**
     * 获取一周的统计数据(折线图)
     */
    @GetMapping("/getWeekStatistics")
    public ResponseResult<LineVo> getWeekStatistics() {

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);

        String end = sdf.format(calendar.getTime());
        calendar.add(Calendar.DATE, -6);
        String start = sdf.format(calendar.getTime());

        QueryWrapper<ShouldCheck> queryWrapper = RoleDetect.roleDetect(new QueryWrapper<>(), ThreadLocalUtil.get("department"), "week", start, end);

        if (queryWrapper == null) {
            return new ResponseResult<>(BizCodeEnum.PRIVILEGE_ERROR);
        }

        queryWrapper.select("atime, status, COUNT(1) AS statusNum").groupBy("atime").groupBy("status");

        List<Map<String, Object>> m = shouldCheckService.listMaps(queryWrapper);
        System.out.println(m);

        // 返回格式
        LineVo lineVo = new LineVo();

        JSONArray response = new JSONArray();
        List<String> label = new ArrayList<>();

        Long[] noCheck = new Long[7];
        Long[] shouldCheck = new Long[7];
        Long[] realCheck = new Long[7];

        for (int i = 0; i < 7; i++) {
            String date = new java.sql.Date(calendar.getTimeInMillis()).toString();
            // 时间一定是有的，不用判断
            label.add(date);
            // 填充默认值
            realCheck[i] = 0L;
            noCheck[i] = 0L;
            for (Map<String, Object> map : m) {
                if (date.equals(map.get("atime").toString())) {
                    if (map.get("status").equals("已检")) {
                        realCheck[i] = (Long) map.getOrDefault("statusNum", 0L);
                    } else if (map.get("status").equals("未检")) {
                        noCheck[i] = (Long) map.getOrDefault("statusNum", 0L);
                    }
                }
            }
            // 算出应检
            shouldCheck[i] = realCheck[i] + noCheck[i];
            calendar.add(Calendar.DATE, 1);
        }

        lineVo.setLabels(label);
        response.add(shouldCheck);
        response.add(realCheck);
        response.add(noCheck);

        lineVo.setDatasets(response);

        return new ResponseResult(BizCodeEnum.SUCCEED, lineVo);
    }


    /**
     * 进行一周核酸记录中应检未检数据的展示 (未使用)
     */
    @GetMapping("/getWeekNoInspect")
    public ResponseResult<Map<String, Object>> getWeekNoInspect() {
        String department = ThreadLocalUtil.get("department");
        QueryWrapper<ShouldCheck> queryWrapper = new QueryWrapper<>();
        // 进行角色身份判断，显示这一周的，可以进行更改
        queryWrapper = RoleDetect.roleDetect(queryWrapper, department, "week", DateUtils.getDate(8).toString(), DateUtils.getDate(9).toString());

        if (queryWrapper == null) {
            return new ResponseResult<>(BizCodeEnum.PRIVILEGE_ERROR);
        }

        queryWrapper.select("count(status) as statusNum")
                .eq("status", "未检")
                .groupBy("atime");

        List<Map<String, Object>> mapList = shouldCheckService.listMaps(queryWrapper);

        if (mapList.size() > 0) {
            return new ResponseResult<>(BizCodeEnum.SUCCEED, mapList);
        } else {
            return new ResponseResult<>(BizCodeEnum.EMPTY_DATA);
        }
    }

}
