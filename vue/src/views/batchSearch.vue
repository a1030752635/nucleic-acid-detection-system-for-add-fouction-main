<template>
  <div>
    <div class="container">
      <el-row :gutter="20">
        <el-col :span="4">

          <el-button
              type="primary"
              icon="el-icon-upload2"
              @click="uploadBatchVisible = true"
          >上传阶段对比名单
          </el-button>

          <!--        <el-upload-->
          <!--            class="upload-demo"-->
          <!--            :headers="headers"-->
          <!--            action="/api/uploadBatchCheck"-->
          <!--            :limit="1"-->
          <!--            accept=".xls,.xlsx"-->
          <!--            :on-success="uploadSuccess"-->
          <!--        >-->
          <!--          &lt;!&ndash;          :before-remove="deleteUploadFile"&ndash;&gt;-->
          <!--          <el-button type="primary" icon="el-icon-upload2">上传批量查询名单</el-button>-->
          <!--        </el-upload>-->
        </el-col>

        <el-col :span="16" style="text-align: center;display:block;">
          <!--        <el-form-->
          <!--            :inline="true"-->
          <!--            :model="searchShouldInspectForm"-->
          <!--            class="demo-form-inline"-->
          <!--        >-->
          <!--          <el-form-item>-->
          <!--            &lt;!&ndash; 日期选择器 &ndash;&gt;-->
          <!--            <div class="demo-date-picker">-->
          <!--              <div class="block">-->
          <!--                <span class="demonstration">选择日期:</span>-->
          <!--                <el-date-picker-->
          <!--                    v-model="selectDateDataForMany"-->
          <!--                    type="daterange"-->
          <!--                    unlink-panels-->
          <!--                    value-format="YYYY-MM-DD"-->
          <!--                    range-separator="到"-->
          <!--                    start-placeholder="开始日期"-->
          <!--                    end-placeholder="结束日期"-->
          <!--                />-->
          <!--              </div>-->
          <!--            </div>-->
          <!--          </el-form-item>-->
          <!--          <el-form-item>-->
          <!--            <el-button type="primary" icon="el-icon-search" @click="onSubmit"-->
          <!--            >搜索-->
          <!--            </el-button>-->
          <!--          </el-form-item>-->
          <!--        </el-form>-->


          <el-form
              :inline="true"
              :model="searchStageShouldCheckForm"
              class="demo-form-inline"
          >
            <el-form-item>
              <div>
                <span class="demonstration">选择日期：</span>
                <el-date-picker
                    v-model="searchStageShouldCheckForm.selectStageDate"
                    type="daterange"
                    unlink-panels
                    value-format="YYYY-MM-DD"
                    range-separator="到"
                    start-placeholder="开始日期"
                    end-placeholder="结束日期"
                ></el-date-picker>
              </div>
            </el-form-item>
            <el-form-item>
              <el-button
                  style="margin-left: 10px"
                  type="primary"
                  icon="el-icon-search" @click="onSubmit"
              >查询
              </el-button>
            </el-form-item>
          </el-form>


        </el-col>
        <el-col :span="4">
          <el-button
              style="float: right"
              type="primary"
              icon="el-icon-download"
              @click="downloadBatchCheckReportFun"
          >下载批量查询报告
          </el-button>
        </el-col>
      </el-row>


      <el-table
          :data="inspectedTableDataForMany"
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
    <!--    上传框弹窗-->
    <el-dialog
        v-model="uploadBatchVisible"
        title="上传文件"
        width="400px"
    >
      <el-upload
          class="upload-demo"
          drag
          :headers="headers"
          accept=".xls,.xlsx"
          action="/api/uploadBatchCheck"
          :on-success="uploadSuccess"
      >
        <i class="el-icon-upload"></i>
        <div class="el-upload__text">
          将文件拖到此处，或<em>点击上传</em>
        </div>
        <div class="el-upload__tip">仅允许导入xls、xlsx格式文件。</div>
      </el-upload>

      <template #footer>
            <span class="dialog-footer">
              <el-button
                  style="float: left"
                  type="success"
                  icon="el-icon-download"
                  plain
                  @click="DownloadHistoryForManyTemplateFun"
              >下载本页模板
              </el-button>
              <el-button type="primary" @click="uploadBatchVisible = false">关闭</el-button>
            </span>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import {onMounted, reactive, ref} from "vue";
import {batchQueryCompareResults} from "../api/batchSearch";
import {ElMessage} from "element-plus";
import {createNoInspectHistory} from "../api/stageShouldCheckUpload";
import {downloadBatchCheckReport} from "../api/download";
import router from "../router";
import {DownloadHistoryForManyTemplate, DownloadShouldInspectionTemplate} from "../api/download";
// import {DownloadHistoryForManyReport, DownloadHistoryForOneReport} from "../api/download";


export default {
  name: "batchSearch",
  setup() {

    // 如果没有登陆就跳转登录页面
    function goLogin() {
      const username = localStorage.getItem("username");
      if (!username) {
        router.push({name: "login"});
      } else {
        // localStorage获取用户名
        const name = localStorage.getItem("username");
      }
    }

    onMounted(() => {
      goLogin();
    });
    // 上传文件带上请求头
    const headers = {
      department: "Bearer " + (encodeURIComponent(localStorage.department) || ""),
    }

    const pageTotal = ref(0);

    // 搜索条件
    const searchStageShouldCheckForm = reactive({
      selectStageDate: "",
    });

    const query = reactive({
      currentPage: 1,
      pageSize: 9,
    });
    // 分页导航
    const handlePageChange = (val) => {
      query.currentPage = val;
      query.pageSize = 9;
      batchQueryCompareResultsFun()
    };
    // 表格数据
    const inspectedTableDataForMany = ref([]);
    // 搜索提交
    const onSubmit = () => {
      if (searchStageShouldCheckForm.selectStageDate === "") {
        ElMessage.warning("请选择搜索时间");
      } else {
        createNoInspectHistory(searchStageShouldCheckForm).then((res) => {
          console.log(res)
          // 跳转页面测试
          ElMessage.success("查询完成");
        })
      }
    };


    function uploadSuccess() {
      ElMessage.success("上传成功");
    }

    // 表格显示数据
    const batchQueryCompareResultsFun = () => {
      batchQueryCompareResults(query).then((res) => {
        console.log(res);
        inspectedTableDataForMany.value = res.data.records;
        pageTotal.value = res.data.total;
      })
    }

    // 下载报告
    const downloadBatchCheckReportFun = () => {
      downloadBatchCheckReport()
    }

    // 下载本页所需模板
    const DownloadHistoryForManyTemplateFun = () => {
      DownloadHistoryForManyTemplate()
    };

    // function deleteUploadFile(file) {
    //   console.log(file.name)
    //   // 点击了取消文件
    //   console.log("点击了取消上传")
    // }

    onMounted(() => {
      batchQueryCompareResultsFun();
    });

    // 上传弹窗
    const uploadBatchVisible = ref(false)

    return {
      uploadBatchVisible,
      headers,
      query,
      pageTotal,
      inspectedTableDataForMany,
      searchStageShouldCheckForm,
      onSubmit,
      // deleteUploadFile,
      // DownloadHistoryForManyReportFun,
      handlePageChange,
      batchQueryCompareResultsFun,
      uploadSuccess,
      downloadBatchCheckReportFun,
      DownloadHistoryForManyTemplateFun,
    };
  },
};
</script>

<style scoped>

</style>