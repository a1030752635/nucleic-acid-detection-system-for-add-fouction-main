<template>
  <div class="container">
    <el-row :gutter="20">
      <el-col :span="8"></el-col>
      <el-col :span="13">
        <!-- 放一个搜索表单-->
<!--        <el-form :inline="true" :model="searchInspectedFormData" class="demo-form-inline">-->
<!--          <el-form-item label="查看个人是否参与核酸检测">-->
<!--            <el-input v-model="searchInspectedFormData.idNumber" placeholder="请输入身份证号"/>-->
<!--          </el-form-item>-->
<!--          <el-form-item>-->
<!--            <el-button type="primary" icon="el-icon-search" @click="searchInspected">搜索</el-button>-->
<!--          </el-form-item>-->
<!--        </el-form>-->
      </el-col>
      <el-col :span="3">
        <el-button
            type="primary"
            icon="el-icon-download"
            @click="DownloadInspectionReportFun"
            style="float: right"
        >下载实检名单
        </el-button
        >
      </el-col>
    </el-row>

    <!--       表格, 按照时间排序-->
    <el-table
        :data="todayInspectedTableData"
        border
        stripe
        :default-sort="{ prop: 'date', order: 'descending' }"
        style="width: 100%;margin-top: 10px"
        ref="multipleTable"
        header-cell-class-name="table-header"
    >
<!--      <el-table-column prop="id" label="序号" align="center"/>-->
      <el-table-column prop="name" label="姓名" align="center"/>
      <el-table-column prop="idNumber" label="身份证号" align="center"/>
      <el-table-column prop="atime" label="核酸检测时间" align="center"/>
      <el-table-column prop="phone" label="联系方式" align="center"/>
      <el-table-column prop="campus" label="所在校区" align="center"/>
    </el-table>

    <div class="pagination">
      <el-pagination
          background
          layout="total, prev, pager, next"
          :current-page="query.currentPage"
          :page-size="query.pageSize"
          :total="pageTotal"
          @current-change="handlePageChange"
      ></el-pagination>
    </div>

  </div>
</template>

<script>
import {ref, reactive, onMounted} from "vue";
import {getTodayAllRealCheckData, getSearchFormData} from "../api/inspected";
import {DownloadInspectionReport} from "../api/download"
import router from "../router";
export default {
  name: "inspected",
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
    const query = reactive({
      currentPage: 1,
      pageSize: 9,
    });
    // 表格总条数
    let pageTotal = ref(0);
    // 搜索框
    const searchInspectedFormData = reactive({
      idNumber: ""
    })

    // 搜索提交
    // const searchInspected = () => {
    //   getSearchFormData(searchInspectedFormData).then((res) => {
    //     todayInspectedTableData.value = res.records;
    //     pageTotal.value = res.total;
    //   })
    // }

    // 表格数据
    const todayInspectedTableData = ref([])
    const getDataInspectedTableDataToday = async () => {
      getTodayAllRealCheckData(query).then((res) => {
        todayInspectedTableData.value = res.records;
        pageTotal.value = res.total;
      })
    }
    // 页面切换
    const handlePageChange = (val) => {
      query.currentPage = val;
      query.pageSize = 9
      getDataInspectedTableDataToday();
    };

    onMounted(() => {
      getDataInspectedTableDataToday()
    });


    const downloadType = reactive({
      status: "已检",
    });
    // 下载报告
    const DownloadInspectionReportFun = () => {
      DownloadInspectionReport(downloadType)
    }

    return {
      query,
      pageTotal,
      todayInspectedTableData,
      searchInspectedFormData,
      // searchInspected,
      getDataInspectedTableDataToday,
      handlePageChange,
      DownloadInspectionReportFun,
    };
  },
};
</script>

<style scoped>

</style>