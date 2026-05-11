<template>
  <div class="container">

    <el-row :gutter="20">
      <el-col :span="24" style="text-align: center;display:block;">
        <!--放一个搜索表单-->
        <el-form
            :inline="true"
            :model="searchFormData14"
            class="demo-form-inline"
        >
          <el-form-item>
            <!-- 日期选择器 -->
            <div class="demo-date-picker">
              <div class="block">
                <span class="demonstration">选择日期:</span>
                <el-date-picker
                    v-model="searchFormData14.selectStageDate"
                    type="daterange"
                    unlink-panels
                    value-format="YYYY-MM-DD"
                    range-separator="到"
                    start-placeholder="开始日期"
                    end-placeholder="结束日期"
                />
              </div>
            </div>
          </el-form-item>
          <el-form-item>
            <el-input
                v-model="searchFormData14.idNumber"
                placeholder="请输入身份证号"
            />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" icon="el-icon-search" @click="onSubmit"
            >查询
            </el-button>
          </el-form-item>
        </el-form>
      </el-col>
<!--      <el-col :span="4">-->
<!--        <el-button-->
<!--            style="float: right"-->
<!--            type="primary"-->
<!--            icon="el-icon-download"-->
<!--            @click="DownloadHistoryForOneReportFun"-->
<!--        >下载报告-->
<!--        </el-button>-->
<!--      </el-col>-->
    </el-row>
    <!--表格-->
    <el-table
        :data="inspectedTableData14"
        border
        stripe
        class="table"
        ref="multipleTable"
        header-cell-class-name="table-header"
        style="width: 100%"
    >
      <!--        <el-table-column prop="id" label="序号" align="center"/>-->
      <el-table-column prop="name" fixed label="姓名" align="center"/>
      <el-table-column prop="department" label="单位" width="170" align="center"/>
      <el-table-column prop="grade" label="班级" align="center"/>
      <el-table-column prop="studentId" label="学号" align="center"/>
      <el-table-column prop="idNumber" label="身份证号" width="170" align="center"/>
      <el-table-column prop="phone" label="联系方式" width="100" align="center"/>
      <el-table-column prop="campus" label="所在校区" align="center"/>
      <el-table-column prop="identity" label="人员类别" align="center"/>
      <el-table-column prop="incount" label="校内核酸检测次数" width="120" align="center"/>
      <el-table-column prop="outcount" label="校外核酸检测次数" width="120" align="center"/>
      <el-table-column prop="reason" label="校外核酸检测说明" width="120" align="center"/>
      <el-table-column prop="allcount" fixed="right" label="核酸检测总次数" width="120" align="center"/>
<!--      <el-table-column prop="muser" fixed="right" label="操作人" align="center"/>-->
    </el-table>

<!--    <div class="pagination">-->
<!--      <el-pagination-->
<!--          background-->
<!--          layout="total, prev, pager, next"-->
<!--          :current-page="query.currentPage"-->
<!--          :page-size="query.pageSize"-->
<!--          :total="pageTotal"-->
<!--          @current-change="handlePageChange"-->
<!--      ></el-pagination>-->
<!--    </div>-->
  </div>
</template>

<script>
import {ref, reactive, onMounted} from "vue";
import {ElMessage, ElMessageBox} from "element-plus";
import {getInspectedTableData, getSearchFormDataByTime} from "../api/search14"
import router from "../router";
// import {DownloadHistoryForOneReport, DownloadNoInspectionReport} from "../api/download";

export default {
  name: "search14",
  setup() {
    // 如果没有登陆就跳转登录页面
    function goLogin() {
      const username = localStorage.getItem("username");
      if (!username) {
        router.push({name: "login"});
      }
    }
    onMounted(() => {
      goLogin();
    });
    const pageTotal = ref(0);

    // 搜索框
    const searchFormData14 = reactive({
      idNumber: "",
      selectStageDate: "",
    });

    const query = reactive({
      currentPage: 1,
      pageSize: 9,
      // data: searchFormData14,
    });

    // 搜索提交
    const onSubmit = () => {
      getSearchFormDataByTime(searchFormData14).then(
          (res) => {
            if(res.code === 10002){
            // if(res.data.records === null){
              ElMessage.warning("没有查找到数据");
              inspectedTableData14.value = null;
            }else{
              inspectedTableData14.value = res.data;
            }
            pageTotal.value = res.data.total;
          });
    };

    // 表格数据
    const inspectedTableData14 = ref([]);
    const getDataInspectedTableData14 = async () => {
      getInspectedTableData(inspectedTableData14).then((res) => {
        console.log(res);
        // inspectedTableData14.value = res;
      });
    };

    // 分页导航
    const handlePageChange = (val) => {
      query.currentPage = val;
      query.pageSize = 9;
      getDataInspectedTableData14()
    };

    // onMounted(() => {
    //   getDataInspectedTableData14();
    // });

    // 下载报告
    const DownloadHistoryForOneReportFun = () => {
      // DownloadHistoryForOneReport(downloadType)
    }

    return {
      query,
      pageTotal,
      inspectedTableData14,
      searchFormData14,
      onSubmit,
      getDataInspectedTableData14,
      handlePageChange,
      DownloadHistoryForOneReportFun,
    };
  },
};
</script>

<style scoped>

</style>