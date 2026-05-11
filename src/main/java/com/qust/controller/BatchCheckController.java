package com.qust.controller;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.support.ExcelTypeEnum;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qust.common.BizCodeEnum;
import com.qust.common.ResponseResult;
import com.qust.common.RoleDetect;
import com.qust.listener.BatchCheckListener;
import com.qust.pojo.BatchCheck;
import com.qust.pojo.OutCheck;
import com.qust.pojo.RealCheck;
import com.qust.pojo.ShouldCheck;
import com.qust.pojo.vo.PageVo;
import com.qust.service.BatchCheckService;
import com.qust.service.OutCheckService;
import com.qust.service.RealCheckService;
import com.qust.service.ShouldCheckService;
import com.qust.util.Custemhandler;
import com.qust.util.DateUtils;
import com.qust.util.ThreadLocalUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 阶段对比查询
 **/
@Slf4j
@RestController
public class BatchCheckController {

    @Resource
    BatchCheckService batchCheckService;

    @Resource
    RealCheckService realCheckService;

    @Resource
    OutCheckService outCheckService;

    @Resource
    ShouldCheckService shouldCheckService;
    
    /**
     * 获取阶段对比和历史查询上传模板
     */
    @GetMapping("/getBatchCheckTemplate")
    public void getBatchCheckTemplate(HttpServletResponse response) throws IOException{
        String excelName = URLEncoder.encode("阶段查询上传模板", "UTF-8");
        response.setCharacterEncoding("utf-8");
        response.setContentType("application/vnd.ms-excel");
        response.setHeader("Content-Disposition", "attachment;filename=" + excelName + ExcelTypeEnum.XLSX.getValue());
        response.setHeader("Access-Control-Expose-Headers", "Content-Disposition");
        WriteSheet writeSheet = EasyExcel.writerSheet(0, "阶段查询上传模板").head(BatchCheck.class).build();
        ExcelWriter excelWriter = EasyExcel.write(response.getOutputStream())
                .registerWriteHandler(new Custemhandler())
                // 只导出指定列
                .includeColumnFiledNames(new HashSet<String>(){{
                    add("department");  add("name");    add("grade");
                    add("studentId");   add("idNumber");add("phone");
                    add("campus");      add("identity");add("note");
                }}).build();
        excelWriter.write(new ArrayList<BatchCheck>(), writeSheet);
        excelWriter.finish();
    }

    /**
     * 阶段对比信息的上传
     */
    @PostMapping("/uploadBatchCheck")
    public ResponseResult<Void> uploadBatchCheck(MultipartFile file) {
        try {
            EasyExcel.read(file.getInputStream(), BatchCheck.class, new BatchCheckListener(batchCheckService)).sheet().doRead();
        } catch (IOException e) {
            log.error("历史数据上传异常:", e);
            return new ResponseResult<>(BizCodeEnum.FAILE.getCode(), "文件上传失败");
        }
        return new ResponseResult<>(BizCodeEnum.SUCCEED);
    }
    
    
    /**
     * 下载阶段应检未检数据
     */
    @PostMapping("/downloadBatchCheck")
    public void downloadBatchCheck(HttpServletResponse response) {
        try {
            String department = ThreadLocalUtil.get("department");
            
            // 获取最新的上传文件
            QueryWrapper<BatchCheck> queryWrapper = new QueryWrapper<>();
            queryWrapper.geSql("id","SELECT Max(id) FROM batch_check");
    
            Date nowTime = batchCheckService.getOne(queryWrapper).getMtime();
    
            String startTime = DateUtils.format(DateUtils.simpleFull, DateUtils.getTimeBeforetime(nowTime, 1));
            String endTime = DateUtils.format(DateUtils.simpleFull, nowTime);
            
            QueryWrapper<BatchCheck> batchCheckQueryWrapper = new QueryWrapper<>();
            
            // 角色判断，不同权限
            batchCheckQueryWrapper = RoleDetect.roleDetect(batchCheckQueryWrapper, department, "batch", startTime, endTime);
            
            if (queryWrapper != null) {
                String excelName = URLEncoder.encode("批量查询表", "UTF-8");
                response.setCharacterEncoding("utf-8");
                response.setContentType("application/vnd.ms-excel");
                response.setHeader("Content-Disposition", "attachment;filename=" + excelName + ExcelTypeEnum.XLSX.getValue());
                response.setHeader("Access-Control-Expose-Headers", "Content-Disposition");
                ExcelWriter excelWriter = EasyExcel.write(response.getOutputStream()).registerWriteHandler(new Custemhandler()).build();
                WriteSheet writeSheet = EasyExcel.writerSheet(0, "批量查询信息").head(BatchCheck.class).build();
                excelWriter.write(batchCheckService.list(batchCheckQueryWrapper), writeSheet);
                excelWriter.finish();
            }
        } catch (Exception e) {
            log.error("报表导出异常:", e);
        }
    }
    
    
    /**
     * 分页获取上传的阶段对比数据
     */
    @PostMapping("/getNoInspectHistoryData")
    public ResponseResult<IPage<BatchCheck>> getInspectedTableDataToday(@RequestBody PageVo query){
        int currentPage = query.getCurrentPage();
        int pageSize = query.getPageSize();
    
        String department = ThreadLocalUtil.get("department");
    
        // 获取最新的上传文件的信息
        QueryWrapper<BatchCheck> queryWrapper = new QueryWrapper<>();
        queryWrapper.geSql("id","SELECT Max(id) FROM batch_check");
        queryWrapper.last("limit 1");
        BatchCheck batchCheck = batchCheckService.getOne(queryWrapper);
        
        if(batchCheck == null){
            return new ResponseResult<>(BizCodeEnum.EMPTY_DATA, new Page<>());
        }
        
        Date nowTime = batchCheck.getMtime();
        
        String a = DateUtils.format(DateUtils.simpleFull, DateUtils.getTimeBeforetime(nowTime, 1));
        String b = DateUtils.format(DateUtils.simpleFull, nowTime);
        
        queryWrapper = new QueryWrapper<>();
        queryWrapper = RoleDetect.roleDetect(queryWrapper, department, "batch", a,  b);
    
        if (queryWrapper == null) {
            return new ResponseResult<>(BizCodeEnum.PRIVILEGE_ERROR);
        }
        
        return new ResponseResult<>(BizCodeEnum.SUCCEED, batchCheckService.page(new Page<>(currentPage, pageSize), queryWrapper));
    }
    
    
    /**
     * 基于上传的数据与校外实检表和校内实检表进行数据统计
     * param example {"selectStageDate": ["2022-5-9", "2022-5-11"]}
     */
    @PostMapping("/createNoInspectHistory")
    public ResponseResult<Void> createNoInspectHistory(@RequestBody String json) {
        String department = ThreadLocalUtil.get("department");
        
        // 要统计的时间段
        JSONArray array = JSONObject.parseObject(json).getJSONArray("selectStageDate");
        String startTime = array.getString(0);
        String endTime = array.getString(1);

        // 获取最新的上传文件的信息
        QueryWrapper<BatchCheck> queryWrapper = new QueryWrapper<>();
        queryWrapper.geSql("id","SELECT Max(id) FROM batch_check");
        queryWrapper.last("limit 1");
        BatchCheck now  = batchCheckService.getOne(queryWrapper);
        
        // 最近上传的一批数据的时间
        Date nowTime = now.getMtime();
        // 向前推一分钟的数据作为一批数据
        String a = DateUtils.format(DateUtils.simpleFull, DateUtils.getTimeBeforetime(nowTime, 1));
        String b = DateUtils.format(DateUtils.simpleFull, nowTime);
        
        QueryWrapper<BatchCheck> idQueryWrapper = RoleDetect.roleDetect(new QueryWrapper<BatchCheck>(), department, "batch", a, b);

        if (idQueryWrapper == null) {
            return new ResponseResult<>(BizCodeEnum.PRIVILEGE_ERROR);
        }
        
        // 获取上传文件的 id, id_number 数据
        idQueryWrapper.select("id, id_number");
    
        // 查出这一批的 id 和 id_number
        final List<Map<String, Object>> batchList = batchCheckService.listMaps(idQueryWrapper);
        
        // 取出这一批人的 id_number
        final List<String> batchIdNumber = new ArrayList<>(batchList.size());
        batchList.forEach(map -> batchIdNumber.add(map.get("id_number").toString()));
        
        // 获取相关 id_number 的统计数目
        QueryWrapper<RealCheck> realCheckQueryWrapper = new QueryWrapper<>();
        realCheckQueryWrapper.between("atime", startTime, endTime);
        realCheckQueryWrapper.select("id_number, count('id_number') AS countNum").in("id_number", batchIdNumber);
        realCheckQueryWrapper.groupBy("id_number");

        QueryWrapper<OutCheck> outCheckQueryWrapper = new QueryWrapper<>();
        outCheckQueryWrapper.between("atime", startTime, endTime);
        outCheckQueryWrapper.select("id_number, count('id_number') AS countNum, group_concat('reason' SEPARATOR ';')").in("id_number", batchIdNumber);
        outCheckQueryWrapper.groupBy("id_number");
        
        // 查出相关 id_number 的统计数目
        final List<Map<String, Object>> realList = realCheckService.listMaps(realCheckQueryWrapper);
        final List<Map<String, Object>> outList = outCheckService.listMaps(outCheckQueryWrapper);

        // 进行批量查询统计表数据的更新
        List<BatchCheck> batchCheckList = new ArrayList<>();
        
        // 根据实检表和校外实检表的数据进行统计
        for(Map<String, Object> map : batchList){
            
            int incount = 0;
            int outcount = 0;
            
            BatchCheck batchCheck = new BatchCheck();
            
            batchCheck.setId(map.get("id"));
            batchCheck.setIdNumber((String)map.get("id_number"));
            
            for(Map<String, Object> realmap : realList){
                if(batchCheck.getIdNumber().equals(realmap.get("id_number"))){
                    incount = ((Long)realmap.get("countNum")).intValue();
                    break;
                }
            }
            
            for(Map<String, Object> outmap : outList){
                if(batchCheck.getIdNumber().equals(outmap.get("id_number"))){
                    outcount = ((Long)outmap.get("countNum")).intValue();
                    batchCheck.setReason(outmap.get("reason").toString());
                    break;
                }
            }
            batchCheck.setIncount(incount);
            batchCheck.setOutcount(outcount);
            batchCheck.setAllcount(incount + outcount);
            batchCheckList.add(batchCheck);
        }

        batchCheckService.updateBatchById(batchCheckList);
        
        return new ResponseResult<>(BizCodeEnum.SUCCEED);
    }

    
    /**
     * 根据身份证查询阶段应检未检信息
     */
    @PostMapping("/getNoInspectHistoryByIdNumber")
    public ResponseResult<IPage<BatchCheck>> getNoInspectHistoryByIdNumber(@RequestBody String json) {
        String department = ThreadLocalUtil.get("department");
        
        JSONObject jsonObject = JSONObject.parseObject(json);
        String idNumber = jsonObject.getString("idNumber");
        
        // 获取最新的上传文件的信息
        QueryWrapper<BatchCheck> queryWrapper = new QueryWrapper<>();
        queryWrapper.geSql("id","SELECT Max(id) FROM batch_check");
        queryWrapper.last("limit 1");
        Date nowTime = batchCheckService.getOne(queryWrapper).getMtime();
        String startTime = DateUtils.format(DateUtils.simpleFull, DateUtils.getTimeBeforetime(nowTime, 1));
        String endTime = DateUtils.format(DateUtils.simpleFull, nowTime);
        
        queryWrapper = RoleDetect.roleDetect(new QueryWrapper<>(), department, "batch", startTime,  endTime);
        if (queryWrapper == null) {
            return new ResponseResult<>(BizCodeEnum.PRIVILEGE_ERROR);
        }
        
        queryWrapper.eq("id_number", idNumber);
        queryWrapper.last("limit 1");
        BatchCheck batchCheck = batchCheckService.getOne(queryWrapper);
    
        return new ResponseResult<>(BizCodeEnum.SUCCEED, new Page<BatchCheck>(1, 1).setTotal(1).setRecords(new ArrayList<BatchCheck>(){{ add(batchCheck); }}));
    }

    
    /**
     * 阶段应检上传表的编辑操作
     */
    @PostMapping("/updateStateShouldCheckById")
    public ResponseResult<BatchCheck> updateNoInspectHistoryById(@RequestBody BatchCheck batchCheck){
        batchCheckService.updateById(batchCheck);
        return new ResponseResult<>(BizCodeEnum.SUCCEED);
    }
    
    
    /**
     * 阶段应检上传表的删除操作
     */
    @PostMapping("/deleteStateShouldCheckById")
    public ResponseResult<Void> deleteNoInspectHistoryById(@RequestBody BatchCheck batchCheck) {
        if(batchCheckService.removeById(batchCheck)){
            return new ResponseResult<>(BizCodeEnum.SUCCEED);
        }else{
            return new ResponseResult<>(BizCodeEnum.FAILE);
        }
    }

    
    /**
     * 阶段检测情况 - 编辑
     */
    @PostMapping("/updateStateShouldNoCheckById")
    public ResponseResult<BatchCheck> updateStateShouldNoCheckById(@RequestBody JSONObject json) throws ParseException {
        String department = ThreadLocalUtil.get("department");
        
        BatchCheck batchCheck = new BatchCheck();
        batchCheck.setId(json.getString("id"));
        batchCheck.setIdNumber(json.getString("idNumber"));
        batchCheck.setName(json.getString("name"));
        batchCheck.setPhone(json.getString("phone"));
        batchCheck.setCampus(json.getString("campus"));
        batchCheck.setStudentId(json.getString("studentId"));
        batchCheck.setGrade(json.getString("grade"));
        batchCheck.setIdentity(json.getString("identity"));
        batchCheck.setDepartment(json.getString("department"));
        batchCheck.setNote(json.getString("note"));
        batchCheck.setReason(json.getString("reason"));
        batchCheck.setIncount(json.getInteger("incount"));
        
        // 校外检测时间和原因
        JSONArray times = json.getJSONArray("datesAndReasons");
        int outCheckCount = 0;
        
        // 添加数据到 outCheck 中
        if(times != null && times.size() != 0){
            
            StringBuilder sb = new StringBuilder(batchCheck.getReason() == null ? "" : batchCheck.getReason());
            
            outCheckCount = times.size();
            List<OutCheck> outCheckList = new ArrayList<>(outCheckCount);
            
            for(int i = 0; i < outCheckCount; i++){
                JSONObject js = times.getJSONObject(i);
                
                OutCheck outCheck = new OutCheck();
                
                // 解析校外检测时间和原因
                outCheck.setAtime(new SimpleDateFormat(DateUtils.dtSimple).parse(js.getString("date")));
                outCheck.setReason(js.getString("reason"));
                
                if(!StringUtils.isEmpty(outCheck.getReason())){
                    sb.append(outCheck.getReason());
                    sb.append(";");
                }
                
                outCheck.setIdNumber(batchCheck.getIdNumber());
                outCheck.setName(batchCheck.getName());
                outCheck.setPhone(batchCheck.getPhone());
                outCheck.setCampus(batchCheck.getCampus());
                outCheck.setMuser(department);
                outCheckList.add(outCheck);
            }
            
            outCheckService.saveBatch(outCheckList);
            // 更新未检原因
            batchCheck.setReason(sb.toString());
        }
        
        // 更新outcheck数目
        Integer out = json.getInteger("outcount");
        Integer all = json.getInteger("allcount");
        
        batchCheck.setOutcount((out == null ? 0 : out) + outCheckCount);
        batchCheck.setAllcount((all == null ? 0 : all) + outCheckCount);
        
        batchCheckService.updateById(batchCheck);
        
        return new ResponseResult<>(BizCodeEnum.SUCCEED);
    }
    
    
    /**
     * 个人历史查询
     * param example {"idNumber": "37XXXXXXXXXXXXX", "selectStageDate": ["2022-5-9","2022-5-11"]}
     */
    @PostMapping("/createNoInspectHistoryByIdNumber")
    public ResponseResult<List<BatchCheck>> createNoInspectHistoryByIdNumber(@RequestBody String json){
        
        JSONObject js = JSONObject.parseObject(json);
        String idNumber = js.getString("idNumber");
        
        JSONArray array = js.getJSONArray("selectStageDate");
        String startTime = array.getString(0);
        String endTime = array.getString(1);
        
        QueryWrapper<ShouldCheck> numQueryWrapper = new QueryWrapper<>();
        numQueryWrapper.eq("id_number", idNumber);
        numQueryWrapper.between("atime", startTime, endTime);
        numQueryWrapper.last("limit 1");
        
        ShouldCheck shouldCheck = shouldCheckService.getOne(numQueryWrapper, false);
        
        // 没查到数据
        if(shouldCheck == null){
            return new ResponseResult<List<BatchCheck>>(BizCodeEnum.EMPTY_DATA, new ArrayList<BatchCheck>());
        }
        
        // 获取相关 id_number 的统计数目
        QueryWrapper<RealCheck> realCheckQueryWrapper = new QueryWrapper<>();
        realCheckQueryWrapper.select("count('id_number') AS countNum");
        realCheckQueryWrapper.eq("id_number", idNumber);
        realCheckQueryWrapper.between("atime", startTime, endTime);
        
        List<Map<String, Object>> realList = realCheckService.listMaps(realCheckQueryWrapper);
        
        int inCount = Integer.parseInt(realList.get(0).get("countNum").toString());
        
        QueryWrapper<OutCheck> reasonQueryWrapper = new QueryWrapper<>();
        reasonQueryWrapper.select("reason");
        reasonQueryWrapper.eq("id_number", idNumber);
        numQueryWrapper.between("atime", startTime, endTime);
        
        int outCount  = 0;
        StringBuilder allReason = new StringBuilder();
        List<Map<String, Object>> reasonList = outCheckService.listMaps(reasonQueryWrapper);
        if(reasonList != null){
            outCount = reasonList.size();
            for(Map<String, Object> stringObjectMap : reasonList){
                if(stringObjectMap.get("reason") != null){
                    allReason.append(stringObjectMap.get("reason")).append(";");
                }
            }
        }

        BatchCheck batchCheck = new BatchCheck();
        batchCheck.setCampus(shouldCheck.getCampus());
        batchCheck.setDepartment(shouldCheck.getDepartment());
        batchCheck.setStudentId(shouldCheck.getStudentId());
        batchCheck.setIdNumber(shouldCheck.getIdNumber());
        batchCheck.setGrade(shouldCheck.getGrade());
        batchCheck.setIdentity(shouldCheck.getIdentity());
        batchCheck.setName(shouldCheck.getName());
        batchCheck.setPhone(shouldCheck.getPhone());
        batchCheck.setNote(shouldCheck.getNote());
        batchCheck.setIncount(inCount);
        batchCheck.setOutcount(outCount);
        batchCheck.setReason(allReason.toString());
        batchCheck.setAllcount(inCount + outCount);
        
        return new ResponseResult<List<BatchCheck>>(BizCodeEnum.SUCCEED, new ArrayList<BatchCheck>(){{add(batchCheck);}});
    }
    
    
    /**
     * 进行最新的历史查询或对比数据的导出（未使用）
     */
    @PostMapping("/exportBatchCheck")
    public void export2Web(HttpServletResponse response, @RequestParam("selectDateData") List<String> selectDateData) {
        try {

            String department = ThreadLocalUtil.get("department");
            // 获取最新的上传文件
            QueryWrapper<BatchCheck> queryWrapper = new QueryWrapper<>();
            queryWrapper.select("Max(atime)");
            Map<String, Object> map = batchCheckService.getMap(queryWrapper);
            Date nowTime = new Date((String)map.get("Max(atime)"));
            
            QueryWrapper<BatchCheck> idQueryWrapper = new QueryWrapper<>();
            
            // 角色判断，不同权限
            idQueryWrapper = RoleDetect.roleDetect(idQueryWrapper, department, "batch", DateUtils.getTimeBeforetime(nowTime, 1).toString(), nowTime.toString());
            
            if (queryWrapper != null) {
                String excelName = URLEncoder.encode("批量查询表", "UTF-8");
                response.setCharacterEncoding("utf-8");
                response.setContentType("application/vnd.ms-excel");
                response.setHeader("Content-Disposition", "attachment;filename=" + excelName + ExcelTypeEnum.XLSX.getValue());
                response.setHeader("Access-Control-Expose-Headers", "Content-Disposition");
                ExcelWriter excelWriter = EasyExcel.write(response.getOutputStream()).registerWriteHandler(new Custemhandler()).build();
                WriteSheet writeSheet = EasyExcel.writerSheet(0, "批量查询信息").head(BatchCheck.class).build();
                excelWriter.write(batchCheckService.list(idQueryWrapper), writeSheet);
                excelWriter.finish();
            }
        } catch (Exception e) {
            log.error("报表导出异常:", e);
        }
    }
    
    /**
     * 获取基于上传的历史数据进行历史统计数据的展示（未使用）
     */
    @PostMapping("/getNoInspectHistory")
    public ResponseResult<List<BatchCheck>> getNoInspectHistory(
            @RequestParam String startTime,
            @RequestParam String endTime,
            @RequestParam(required = false) Integer num,
            @RequestParam(required = false) String idNumber) {
        
        String department = ThreadLocalUtil.get("department");
        QueryWrapper<BatchCheck> endQueryWrapper = new QueryWrapper<>();
        endQueryWrapper = RoleDetect.roleDetect(endQueryWrapper, department, "history", startTime, endTime);
        
        if (endQueryWrapper == null) {
            return new ResponseResult<>(BizCodeEnum.PRIVILEGE_ERROR);
        }
        
        if (idNumber != null) {
            endQueryWrapper.eq("id_number", idNumber);
        }
        
        if (num != null) {
            endQueryWrapper.le("incount", num);
        }

        List<BatchCheck> batchCheckList = batchCheckService.list(endQueryWrapper);
        return new ResponseResult<List<BatchCheck>>(BizCodeEnum.SUCCEED, batchCheckList);
        
    }
    
}
