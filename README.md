# 前后端接口联调进度
### 登录页
- [x] 登陆
### 系统首页
- [x] 右上角用户名
- [x] 分栏三值(应检未检，应检，实检)
- [ ] 最近一周应检未检趋势图(暂时不写)
- [x] 学院上传统计筛选表
### 上传实检名单
- [x] 校医院实检名单上传接口
### 今日检验
#### 今日应检
- [x] 各学院应检名单上传接口
- [x] 今日应检表展示
- [x] 今日应检表编辑
- [x] 今日应检表删除
- [x] 根据身份证号查询今日应检搜索按钮
- [x] 核查按钮
- [x] 分页操作
#### 今日实检
- [x] 下载报告
- [x] 今日实检表展示
- [x] 分页操作
#### 应检未检
- [x] 下载应检未检报告
- [x] 今日应检未检表展示
- [x] 根据身份证号查今日应检未检数据
- [x] 分页操作
### 阶段对比
#### 阶段应检上传
- [x] 上传阶段应检名单
- [x] 阶段应检查询表显示
- [x] 阶段应检查询表编辑
- [x] 根据时间段比对
- [x] 分页操作
- [x] 导出批量查询数据
#### 阶段应检未检
- [x] 阶段数据查询表显示
- [x] 阶段应检未检查询表编辑
- [x] 根据身份证号查询阶段应检未检查询表
- [x] 分页操作
- [x] 导出批量查询数据
### 历史查询(优先阶段对比)
#### 个人查询
- [ ] 下载个人查询报告（暂时不写）
- [x] 个人查询表展示
- [x] 根据身份证号和日期查历史数据
- [x] 分页操作
#### 批量查询
- [x] 上传批量应检名单
- [x] 批量数据查询表显示
- [x] 根据时间段查询
- [x] 分页操作
- [x] 导出批量查询数据






# 后端给的接口
    /**
    * @MethodName:uploadBatchCheck
    * @Description:   进行历史数据的对比和查询信息的上传  @PostMapping("/uploadBatchCheck")
    * @Param: [file]
    * @return: com.qust.common.ResponseResult
    * @Author: coolSeason
    * @Date: 2022/5/7
    * TODO
    */

    /**
    * @MethodName:export2Web
    * @Description:  进行最新的历史查询或对比数据的导出 @PostMapping("/exportBatchCheck")
    * @Param: [request, response, selectDateData]
    * @return: com.qust.common.ResponseResult
    * @Author: coolSeason
    * @Date: 2022/5/7
    * TODO
    */


    /**
    * @MethodName:createNoInspectHistory
    * @Description:  基于上传的历史数据与校外实检表和校内实检表进行数据统计   @PostMapping("/createNoInspectHistory")
    * @Param: [request, selectDateData]
    * @return: com.qust.common.ResponseResult<com.qust.pojo.BatchCheck>
    * @Author: coolSeason
    * @Date: 2022/5/7
    * TODO
    */


    /**
    * @MethodName:getNoInspectHistory
    * @Description:  获取基于上传的历史数据进行历史统计数据的展示  @PostMapping("/getNoInspectHistory")
    * @Param: [request, selectDateData, num]
    * @return: com.qust.common.ResponseResult<com.qust.pojo.BatchCheck>
    * @Author: coolSeason
    * @Date: 2022/5/7
    * TODO
    */

    /**
    * @MethodName:updateNoInspectHistoryById
    * @Description:  更新一条统计后的数据  @PostMapping("/updateNoInspectHistoryById")
    * @Param: [request, batchCheck, outCheckDates]
    * @return: com.qust.common.ResponseResult<com.qust.pojo.BatchCheck>
    * @Author: coolSeason
    * @Date: 2022/5/7
    * TODO
    */

    /**
    * @MethodName:login
    * @Description: 用户登录
    * @Param: [request, user]
    * @return: com.qust.common.ResponseResult<com.qust.pojo.Quser>
    * @Author: coolSeason
    * @Date: 2022/5/4
    * TODO
    */

    /**
    * @MethodName:getCollegeSubmittedData
    * @Description:  当日分组获取已上传部门数据
    * @Param: [request]
    * @return: com.qust.common.ResponseResult<java.util.List<java.util.Map<java.lang.String,java.lang.Object>>>
    * @Author: coolSeason
    * @Date: 2022/5/6
    * TODO
    */

    /**
    * @MethodName:getThreeValue
    * @Description:  获取当日的补检数目、实检数目、应检未检数据
    * @Param: [request]
    * @return: com.qust.common.ResponseResult<java.util.Map<java.lang.String,java.lang.Object>>
    * @Author: coolSeason
    * @Date: 2022/5/6
    * TODO
    */


    /**
    * @MethodName:getWeekNoInspect
    * @Description:  进行一周核酸记录中应检未检数据的展示
    * @Param: [request]
    * @return: com.qust.common.ResponseResult<java.util.Map<java.lang.String,java.lang.Object>>
    * @Author: coolSeason
    * @Date: 2022/5/6
    * TODO
    */

    /**
    * @MethodName:upload
    * @Description:   上传当日实检数据
    * @Param: [file]
    * @return: com.qust.common.ResponseResult
    * @Author: coolSeason
    * @Date: 2022/5/6
    * TODO
    */

    /**
    * @MethodName:export2Web
    * @Description:  管理员进行实检数据导出
    * @Param: [response]
    * @return: void
    * @Author: coolSeason
    * @Date: 2022/5/6
    * TODO
    */

    /**
    * @MethodName:getInspectedTableDataToday
    * @Description: 分页获取当日实检数据，超级管理员可以查看
    * @Param: [request, currentPage, pageSize]
    * @return: com.baomidou.mybatisplus.core.metadata.IPage<com.qust.pojo.RealCheck>
    * @Author: coolSeason
    * @Date: 2022/5/6
    * TODO
    */

    /**
    * @MethodName:upload
    * @Description: 上传当日应检数据
    * @Param: [file]
    * @return: java.lang.String
    * @Author: coolSeason
    * @Date: 2022/5/6
    */

    /**
    * @MethodName:export2Web
    * @Description:  导出当日应检实检、应检未检、补检的数据
    * @Param: [response]
    * @return: void
    * @Author: coolSeason
    * @Date: 2022/5/6
    */

    /**
    * @MethodName:getShouldInspectTableData
    * @Description: 分页获取应检未检数据
    * @Param: [request, currentPage, pageSize]
    * @return: com.baomidou.mybatisplus.core.metadata.IPage<com.qust.pojo.ShouldCheck>
    * @Author: coolSeason
    * @Date: 2022/5/6
    */

    /**
     * @MethodName:findNoInspectToday
     * @Description:  生成当日应检未检数据
     * @Param: [request]
     * @return: com.qust.common.ResponseResult<com.qust.pojo.ShouldCheck>
     * @Author: coolSeason
     * @Date: 2022/5/6
     * TODO
     */

    /**
    * @MethodName:getShouldInspectFormDataByIdnumber
    * @Description: 通过身份证进行当日应检数据查询
    * @Param: [request, idnumber]
    * @return: com.qust.common.ResponseResult<com.qust.pojo.ShouldCheck>
    * @Author: coolSeason
    * @Date: 2022/5/6
    * TODO
    */

    /**
    * @MethodName:editSaveNoInspect
    * @Description:  根据ID，更新指定的一条当日应检数据
    * @Param: [request, shouldCheck]
    * @return: com.qust.common.ResponseResult<com.qust.pojo.ShouldCheck>
    * @Author: coolSeason
    * @Date: 2022/5/6
    * TODO
    */

    /**
     * @MethodName:editSaveNoInspect
     * @Description:  根据ID，删除指定的一条当日应检数据
     * @Param: [request, shouldCheck]
     * @return: com.qust.common.ResponseResult<com.qust.pojo.ShouldCheck>
     * @Author: coolSeason
     * @Date: 2022/5/6
     * TODO
     */

    /**
    * @MethodName:deleteErrorInspect
    * @Description: 删除今日上传所有的应检数据
    * @Param: [request]
    * @return: com.qust.common.ResponseResult<com.qust.pojo.ShouldCheck>
    * @Author: coolSeason
    * @Date: 2022/5/6
    * TODO
    */


