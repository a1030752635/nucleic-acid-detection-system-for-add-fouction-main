package com.qust.controller;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.support.ExcelTypeEnum;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qust.common.BizCodeEnum;
import com.qust.common.ResponseResult;
import com.qust.common.RoleDetect;
import com.qust.listener.ShouldCheckListener;
import com.qust.pojo.OutCheck;
import com.qust.pojo.RealCheck;
import com.qust.pojo.ShouldCheck;
import com.qust.pojo.vo.PageVo;
import com.qust.service.OutCheckService;
import com.qust.service.RealCheckService;
import com.qust.service.ShouldCheckService;
import com.qust.util.Custemhandler;
import com.qust.util.DateUtils;
import com.qust.util.ThreadLocalUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

/**
 * 核酸应检的表示层
 **/
@Slf4j
@RestController
public class ShouldCheckController {

    @Resource
    ShouldCheckService shouldCheckService;

    @Resource
    RealCheckService realCheckService;
    
    @Resource
    OutCheckService outCheckService;
    
    /**
     * 获取应检上传模板
     */
    @GetMapping("/getShoudCheckTemplate")
    public void getShoudCheckTemplate(HttpServletResponse response) throws IOException{
        String excelName = URLEncoder.encode("核酸应检上传模板", "UTF-8");
        response.setCharacterEncoding("utf-8");
        response.setContentType("application/vnd.ms-excel");
        response.setHeader("Content-Disposition", "attachment;filename=" + excelName + ExcelTypeEnum.XLSX.getValue());
        response.setHeader("Access-Control-Expose-Headers", "Content-Disposition");
        WriteSheet writeSheet = EasyExcel.writerSheet(0, "应检上传模板").head(ShouldCheck.class).build();
        ExcelWriter excelWriter = EasyExcel.write(response.getOutputStream())
                .registerWriteHandler(new Custemhandler())
                // 只导出指定列
                .includeColumnFiledNames(new HashSet<String>(){{
                    add("department");  add("name");    add("grade");
                    add("studentId");   add("idNumber");add("phone");
                    add("campus");      add("identity");add("atime");
                    add("note");
                }}).build();
        excelWriter.write(new ArrayList<ShouldCheck>(), writeSheet);
        excelWriter.finish();
    }
    
    
    /**
     * 上传昨日应检数据
     */
    @PostMapping("/uploadShouldCheckToday")
    public ResponseResult<Void> upload(MultipartFile file) {
        
        // 读入昨日的应检数据
        try{
            EasyExcel.read(file.getInputStream(), ShouldCheck.class, new ShouldCheckListener(shouldCheckService)).sheet().doRead();
        }catch (IOException e){
            log.error("应检数据上传异常:", e);
            return new ResponseResult<>(BizCodeEnum.FAILE.getCode(), "文件上传失败");
        }
        
        // 额外添加上前日的补检数据
        shouldCheckService.insertMendCheck(ThreadLocalUtil.get("department"));
        
        return new ResponseResult<>(BizCodeEnum.SUCCEED);
    }
    
    /**
     * 导出昨日已检、未检的数据，参数缺省时，导出昨日全部应检数据
     * param example: {"status": "已检"}
     */
    @PostMapping("/exportShouldCheckToday")
    public void export2Web(HttpServletResponse response, @RequestBody(required = false) String json) {
        try {
            String department = ThreadLocalUtil.get("department");

            // 进行角色身份的判断
            QueryWrapper<ShouldCheck> queryWrapper = new QueryWrapper<>();
            queryWrapper = RoleDetect.roleDetect(queryWrapper, department, "today", DateUtils.getPastDateStr(1), null);

            if (queryWrapper != null) {
                String status = null;

                // 对核酸状态进行判断后下载不同数据
                if (json != null && !json.isEmpty()) {
                    status = JSONObject.parseObject(json).getString("status");
                }

                if (status == null) {
                    status = "应检";
                } else {
                    queryWrapper.eq("status", status);
                }

                String excelName = URLEncoder.encode(DateUtils.getPastDateStr(1) + status, "UTF-8");

                response.setCharacterEncoding("utf-8");
                response.setContentType("application/vnd.ms-excel");
                response.setHeader("Content-Disposition", "attachment;filename=" + excelName + ExcelTypeEnum.XLSX.getValue());
                response.setHeader("Access-Control-Expose-Headers", "Content-Disposition");

                ExcelWriter excelWriter = EasyExcel.write(response.getOutputStream()).registerWriteHandler(new Custemhandler()).build();
                WriteSheet writeSheet = EasyExcel.writerSheet(0, status).head(ShouldCheck.class).build();
                excelWriter.write(shouldCheckService.list(queryWrapper), writeSheet);
                excelWriter.finish();
            }
        } catch (Exception e) {
            log.error("报表导出异常:", e);
        }
    }

    /**
    * 下载历史核酸检测文档
     * param example: {"selectStageDate": ['2022-5-10', '2022-5-11']}
     * 第二个时间选填，可以与第一个时间相同
    */
    @PostMapping("/exportShouldCheckHistory")
    public void exportShouldCheckHistory(HttpServletResponse response, @RequestBody String json){
        try{
            // 要统计的时间段
            JSONArray array = JSONObject.parseObject(json).getJSONArray("selectStageDate");
            String startTime = array.getString(0);
            String endTime = array.getString(1);
            
            if(startTime == null){
                return;
            }
            
            // 进行角色身份的判断
            QueryWrapper<ShouldCheck> queryWrapper = RoleDetect.roleDetect(new QueryWrapper<>(), ThreadLocalUtil.get("department"), "history", startTime, endTime);

            String excelName;
            if(endTime == null || startTime.equals(endTime)){
                excelName = URLEncoder.encode(startTime + "核酸检测情况", "UTF-8");
            }else{
                excelName = URLEncoder.encode(startTime + "-" + endTime  + "核酸检测情况", "UTF-8");
            }
            
            response.setCharacterEncoding("utf-8");
            response.setContentType("application/vnd.ms-excel");
            response.setHeader("Content-Disposition", "attachment;filename=" + excelName + ExcelTypeEnum.XLSX.getValue());
            response.setHeader("Access-Control-Expose-Headers", "Content-Disposition");
            ExcelWriter excelWriter = EasyExcel.write(response.getOutputStream()).registerWriteHandler(new Custemhandler()).build();
            WriteSheet writeSheet = EasyExcel.writerSheet(0, "实检信息").head(ShouldCheck.class).build();
            excelWriter.write(shouldCheckService.list(queryWrapper), writeSheet);
            excelWriter.finish();

        }catch(Exception e){
            log.error("报表导出异常:", e);
        }
    }

    /**
     * 分页获取昨日应检数据
     */
    @PostMapping("/getShouldInspectTableData")
    public ResponseResult<IPage<ShouldCheck>> getShouldInspectTableData(@RequestBody PageVo query){
        int currentPage = query.getCurrentPage();
        int pageSize = query.getPageSize();
        QueryWrapper<ShouldCheck> queryWrapper = RoleDetect.roleDetect(new QueryWrapper<>(), ThreadLocalUtil.get("department"), "today", DateUtils.getPastDateStr(1), null);
        return new ResponseResult<>(BizCodeEnum.SUCCEED, shouldCheckService.page(new Page<>(currentPage, pageSize), queryWrapper));
    }

    /**
     * 分页获取昨日应检未检数据
     */
    @PostMapping("/getNoInspectTableData")
    public ResponseResult<IPage<ShouldCheck>> getNoInspectTableData(@RequestBody PageVo query){
        int currentPage = query.getCurrentPage();
        int pageSize = query.getPageSize();
        String department = ThreadLocalUtil.get("department");
        
        QueryWrapper<ShouldCheck> queryWrapper = RoleDetect.roleDetect(new QueryWrapper<>(), department, "today", DateUtils.getPastDateStr(1), null);
        
        if(queryWrapper == null){
            return new ResponseResult<>(BizCodeEnum.PRIVILEGE_ERROR);
        }
        
        queryWrapper.eq("status", "未检");
        return new ResponseResult<>(BizCodeEnum.SUCCEED, shouldCheckService.page(new Page<>(currentPage, pageSize), queryWrapper));
    }

    /**
     * 生成昨日应检未检数据
     */
    @GetMapping("/createNoInspectToday")
    public ResponseResult<Void> findNoInspectToday(){
        QueryWrapper<RealCheck> realqueryWrapper = new QueryWrapper<>();
        realqueryWrapper.eq("atime", DateUtils.getPastDateStr(1));
        realqueryWrapper.select("id_number");
        // 获取昨日实检数据
        List<Object> list = realCheckService.listObjs(realqueryWrapper);
        
        // 没有数据则认为未上传实检数据
        if(list.isEmpty()){
            return new ResponseResult<>(BizCodeEnum.NO_REAL_CHECK_DATA);
        }
        
        try{
            // 根据实检数据更新应检表的数据状态
            // 只能生成自己学院的应检未检数据
            UpdateWrapper<ShouldCheck> updateWrapper = RoleDetect.roleDetect(new UpdateWrapper<>(), ThreadLocalUtil.get("department"));
            updateWrapper.eq("atime", DateUtils.getPastDateStr(1));
            updateWrapper.in("id_number", list).set("status", "已检");
            shouldCheckService.update(updateWrapper);
            
            // 把未检的人设置为明天补检
            updateWrapper = RoleDetect.roleDetect(new UpdateWrapper<>(), ThreadLocalUtil.get("department"));
            updateWrapper.eq("atime", DateUtils.getPastDateStr(1));
            updateWrapper.eq("status", "未检").set("is_tomorrow", "是");
            shouldCheckService.update(updateWrapper);
            
            return new ResponseResult<>(BizCodeEnum.SUCCEED);
        } catch (Exception e) {
            log.error("生成应检未检错误", e);
            return new ResponseResult<>(BizCodeEnum.FAILE);
        }
    }


    /**
     * 通过身份证进行昨日应检数据查询
     *
     * @param json 身份证号
     */
    @PostMapping("/getShouldInspectFormDataByIdnumber")
    public ResponseResult<IPage<ShouldCheck>> getShouldInspectFormDataByIdnumber(@RequestBody String json){
        String department = ThreadLocalUtil.get("department");
        JSONObject jsonObject = JSONObject.parseObject(json);
        String idNumber = jsonObject.getString("idNumber");
        
        // 角色身份判断
        QueryWrapper<ShouldCheck> queryWrapper = RoleDetect.roleDetect(new QueryWrapper<>(), department, "today", DateUtils.getPastDateStr(1), null);

        if (queryWrapper == null) {
            return new ResponseResult<>(BizCodeEnum.PRIVILEGE_ERROR);
        }

        queryWrapper.eq("id_number", idNumber);
        queryWrapper.last("limit 1");
        ShouldCheck shouldCheck = shouldCheckService.getOne(queryWrapper);

        return new ResponseResult<>(BizCodeEnum.SUCCEED,
                new Page<ShouldCheck>(1, 1)
                        .setTotal(1)
                        .setRecords(new ArrayList<ShouldCheck>() {{ add(shouldCheck); }})
        );
    }

    /**
     * 通过身份证进行昨日应检未检数据查询
     *
     * @param json 身份证号
     */
    @PostMapping("/getNoInspectFormDataByIdNumber")
    public ResponseResult<IPage<ShouldCheck>> getNoInspectFormDataByIdNumber(@RequestBody String json) throws ParseException {
        String department = ThreadLocalUtil.get("department");
        JSONObject jsonObject = JSONObject.parseObject(json);
        String idNumber = jsonObject.getString("idNumber");
        // 角色身份判断
        QueryWrapper<ShouldCheck> queryWrapper = new QueryWrapper<>();
        queryWrapper = RoleDetect.roleDetect(queryWrapper, department, "today", DateUtils.getPastDateStr(1), null);
        if (queryWrapper == null) {
            return new ResponseResult<>(BizCodeEnum.PRIVILEGE_ERROR);
        }

        queryWrapper.eq("id_number", idNumber)
                .eq("status", "未检");
        queryWrapper.last("limit 1");
        ShouldCheck shouldCheck = shouldCheckService.getOne(queryWrapper);

        return new ResponseResult<>(BizCodeEnum.SUCCEED,
                new Page<ShouldCheck>(1, 1)
                        .setTotal(1)
                        .setRecords(new ArrayList<ShouldCheck>() {{
                            add(shouldCheck);
                        }})
        );
    }


    /**
     * 根据ID，更新指定的一条昨日应检数据
     *
     * @param shouldCheck 昨日应检数据
     */
    @PostMapping("/editSaveNoInspect")
    public ResponseResult<ShouldCheck> editSaveNoInspect(@RequestBody ShouldCheck shouldCheck){
        String department = ThreadLocalUtil.get("department");
        // 如果是在校外检测需要要添加一条outcheck数据
        if("是".equals(shouldCheck.getIsSchool())){
            OutCheck outCheck = new OutCheck();
            // 添加的校外检测时间默认为昨天
            outCheck.setAtime(DateUtils.getPastDate(1));
            outCheck.setReason(shouldCheck.getReason());
            outCheck.setIdNumber(shouldCheck.getIdNumber());
            outCheck.setName(shouldCheck.getName());
            outCheck.setPhone(shouldCheck.getPhone());
            outCheck.setCampus(shouldCheck.getCampus());
            outCheck.setMuser(department);
            outCheckService.save(outCheck);
        }

        shouldCheck.setMuser(department);
        if (shouldCheckService.updateById(shouldCheck)) {
            // shouldCheck.setAtime(DateUtils.getAfterOneDateTime(new Date()));
            return new ResponseResult<>(BizCodeEnum.SUCCEED);
        } else {
            return new ResponseResult<>(BizCodeEnum.FAILE);
        }
    }


    /**
     * 根据ID，删除指定的一条当日应检数据
     */
    @PostMapping("/deleteSaveNoInspect")
    public ResponseResult<ShouldCheck> deleteSaveNoInspect(@RequestBody ShouldCheck shouldCheck){
        if(shouldCheckService.removeById(shouldCheck)){
            return new ResponseResult<>(BizCodeEnum.SUCCEED);
        }else{
            return new ResponseResult<>(BizCodeEnum.FAILE);
        }
    }


    /**
     * 删除今日上传的昨日应检数据
     */
    @GetMapping("/deleteErrorInspect")
    public ResponseResult<Void> deleteErrorInspect(){
        // 角色身份判断
        QueryWrapper<ShouldCheck> queryWrapper = RoleDetect.roleDetect(new QueryWrapper<>(),ThreadLocalUtil.get("department"), "today", DateUtils.getPastDateStr(1), null);
        
        if(queryWrapper == null){
            return new ResponseResult<>(BizCodeEnum.PRIVILEGE_ERROR);
        }else if(shouldCheckService.remove(queryWrapper)){
            return new ResponseResult<>(BizCodeEnum.SUCCEED);
        }else{
            return new ResponseResult<>(BizCodeEnum.FAILE);
        }
    }

    /**
     * 分页获取全部个人实检数据，只有超级管理员能看
     */
    @PostMapping("/getSearchFormDataByTime")
    public ResponseResult<IPage<ShouldCheck>> getSearchFormDataByTime(@RequestBody String json){
        JSONObject jsonObject = JSONObject.parseObject(json);
        int currentPage = Integer.parseInt(jsonObject.get("currentPage").toString());
        int pageSize = Integer.parseInt(jsonObject.get("pageSize").toString());
        jsonObject = (JSONObject) jsonObject.get("data");
        JSONArray queryArray = (JSONArray) jsonObject.get("selectDateData14");
        String startTime = queryArray.get(0).toString();
        String endTime = queryArray.get(1).toString();
        String idNumber = jsonObject.get("idNumber").toString();

        if ("超级管理员".equals(ThreadLocalUtil.get("department"))) {
            QueryWrapper<ShouldCheck> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("id_number", idNumber)
                    .ge("mtime", startTime)
                    .le("mtime", endTime);
            return new ResponseResult<>(BizCodeEnum.SUCCEED, shouldCheckService.page(new Page<>(currentPage, pageSize), queryWrapper));
        } else {
            return new ResponseResult<>(BizCodeEnum.PRIVILEGE_ERROR);
        }
    }


    //    /**
//     * @MethodName:export2Web
//     * @Description:  导出当日应检未检数据表
//     * @Param: [response]
//     * @return: void
//     * @Author: coolSeason
//     * @Date: 2022/5/6
//     */
//
//    @GetMapping("/exportNoShouldCheckToday")
//    public ResponseResult exportNoShouldCheck(HttpServletResponse response,HttpServletRequest request) {
//        try {
//
//            String department = request.getHeader("department");
//            QueryWrapper queryWrapper = new QueryWrapper();
//            queryWrapper = RoleDetect.roleDetect(queryWrapper, department, "today", DateUtils.getPastDate(1), null);
//            if (null == queryWrapper) {
//                return new ResponseResult(BizCodeEnum.ROLE_ERROR);
//            } else {
//                queryWrapper.eq("status", "未检");
//                ShouldCheckUtils.export2Web(response, DateUtils.getPastDate(1)+"未检表", "未检信息", ShouldCheck.class, shouldCheckService.list(queryWrapper));
//            }
//        }catch (Exception e) {
//        log.error("报表导出异常:", e);
//        }
//        return new ResponseResult(BizCodeEnum.SUCCEED);
//    }
//
//
//    /**
//     * @MethodName:export2Web
//     * @Description:  导出当日补检数据表
//     * @Param: [response]
//     * @return: void
//     * @Author: coolSeason
//     * @Date: 2022/5/6
//     */
//
//    @GetMapping("/exportAgianShouldCheckToday")
//    public ResponseResult exportAgianShouldCheck(HttpServletResponse response,HttpServletRequest request) {
//        try {
//
//            String department = request.getHeader("department");
//            QueryWrapper queryWrapper = new QueryWrapper();
//            queryWrapper = RoleDetect.roleDetect(queryWrapper, department, "today", DateUtils.getPastDate(1), null);
//            if (null == queryWrapper) {
//                return new ResponseResult(BizCodeEnum.ROLE_ERROR);
//            } else {
//                queryWrapper.eq("status", "补检");
//                ShouldCheckUtils.export2Web(response, DateUtils.getPastDate(1) + "补检表", "补检信息", ShouldCheck.class, shouldCheckService.list(queryWrapper));
//            }
//        }catch (Exception e) {
//            log.error("报表导出异常:", e);
//        }
//        return new ResponseResult(BizCodeEnum.SUCCEED);
//    }

}
