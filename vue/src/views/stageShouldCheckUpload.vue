<template>
  <div>
    <div class="container">
      <el-row :gutter="20" class="handle-box">
        <el-col :span="4">
          <el-button
              type="primary"
              icon="el-icon-upload2"
              @click="uploadVisible = true"
          >上传阶段对比名单
          </el-button>
        </el-col>

        <el-col :span="16" style="text-align: center;display:block;">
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
                  icon="el-icon-refresh"
                  @click="compareStageFun"
              >比对
              </el-button>
            </el-form-item>
          </el-form>
        </el-col>
        <el-col :span="4">
<!--          <el-button-->
<!--              style="float: right"-->
<!--              type="primary"-->
<!--              icon="el-icon-download"-->
<!--              @click="noFunctionDef"-->
<!--          >下载报告-->
<!--          </el-button-->
<!--          >-->
        </el-col>
      </el-row>

      <el-table
          :data="stageShouldCheckTableData"
          border
          stripe
          class="table"
          ref="multipleTable"
          header-cell-class-name="table-header"
      >
        <!--      <el-table-column prop="id" label="序号" align="center"/>-->
        <el-table-column prop="department" label="单位" align="center"/>
        <el-table-column prop="name" label="姓名" align="center"/>
        <el-table-column prop="grade" label="班级" align="center"/>
        <el-table-column prop="student_id" label="学号" align="center"/>
        <el-table-column prop="idNumber" label="身份证号" width="170px" align="center"/>
        <el-table-column prop="phone" label="联系方式" align="center"/>
        <el-table-column prop="campus" label="所在校区" align="center"/>
        <el-table-column prop="identity" label="人员类别" align="center"/>
        <el-table-column prop="note" label="备注" align="center"/>
        <el-table-column label="操作" align="center">
          <template #default="scope">
            <el-button
                type="text"
                icon="el-icon-edit"
                @click="handleEdit(scope.$index, scope.row)"
            >编辑
            </el-button>
<!--            <el-button-->
<!--                type="text"-->
<!--                icon="el-icon-delete"-->
<!--                class="red"-->
<!--                @click="handleDelete(scope.$index, scope.row)"-->
<!--            >删除-->
<!--            </el-button>-->
          </template>
        </el-table-column>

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
    <!-- 编辑弹出框 -->
    <el-dialog title="编辑" v-model="editVisible" width="30%">
      <el-form label-width="100px">
        <el-form-item label="单位">
          <el-input v-model="editStateShouldInspectOption.department"></el-input>
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="editStateShouldInspectOption.name"></el-input>
        </el-form-item>
        <el-form-item label="班级">
          <el-input v-model="editStateShouldInspectOption.grade"></el-input>
        </el-form-item>
        <el-form-item label="学号">
          <el-input v-model="editStateShouldInspectOption.studentId"></el-input>
        </el-form-item>
        <el-form-item label="身份证号">
          <el-input v-model="editStateShouldInspectOption.idNumber"></el-input>
        </el-form-item>
        <el-form-item label="联系方式">
          <el-input v-model="editStateShouldInspectOption.phone"></el-input>
        </el-form-item>
        <el-form-item label="所在校区">
          <el-input v-model="editStateShouldInspectOption.campus"></el-input>
        </el-form-item>
        <el-form-item label="人员类别">
          <el-input v-model="editStateShouldInspectOption.identity"></el-input>
        </el-form-item>

      </el-form>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="editVisible = false">取 消</el-button>
          <el-button type="primary" @click="saveEdit(editStateShouldInspectOption)">确 定</el-button>
        </span>
      </template>
    </el-dialog>

    <!--    上传框弹窗-->
    <el-dialog
        v-model="uploadVisible"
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
                  @click="DownloadStageTemplateFun"
              >下载本页模板
              </el-button>
              <el-button type="primary" @click="uploadVisible = false">关闭</el-button>
            </span>
      </template>
    </el-dialog>


  </div>
</template>


<script>
import {onMounted, reactive, ref} from "vue";
import {ElMessage, ElMessageBox} from "element-plus";
import {
  getNoInspectHistoryData,
  deleteStageShouldCheckTable,
  updateStateShouldCheckById,
  createNoInspectHistory
} from "../api/stageShouldCheckUpload"
import router from "../router";
import storage from "../utils/storage";
import {DownloadShouldInspectionTemplate, DownloadStageTemplate} from "../api/download";

export default {
  name: "stageShouldCheckUpload",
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

    // 上传文件带上请求头
    const headers = {
      department: "Bearer "+ (encodeURIComponent(localStorage.department) || ""),
    }

    const query = reactive({
      currentPage: 1,
      pageSize: 9,
    });
    // 分页导航
    const handlePageChange = (val) => {
      query.currentPage = val;
      query.pageSize = 9
      getStageShouldCheckTableFun()
    };

    const searchStageShouldCheckForm = reactive({
      selectStageDate: ""
    })

    // 表格数据
    const stageShouldCheckTableData = ref([]);
    // 总条数
    const pageTotal = ref(0);


    // 表格编辑时弹窗和保存
    const editVisible = ref(false);
    // 弹出框
    let editStateShouldInspectOption = reactive({
      id: "",
      department: "",
      name: "",
      grade: "",
      studentId: "",
      idNumber: "",
      phone: "",
      campus: "",
      identity: "",
    });
    let idx = -1;
    const handleEdit = (index, row) => {
      idx = index;
      Object.keys(editStateShouldInspectOption).forEach((item) => {
        editStateShouldInspectOption[item] = row[item];
      });
      editVisible.value = true;
    };

    const saveEdit = (editStateShouldInspectOption) => {
      editVisible.value = false;
      // ElMessage.success(`修改第 ${idx + 1} 行成功`);
      ElMessage.success(`修改成功`);
      updateStateShouldCheckById(editStateShouldInspectOption).then(
          (res) => {
            // 返回值是 200 成功
          }
      );

      Object.keys(editStateShouldInspectOption).forEach((item) => {
        stageShouldCheckTableData.value[idx][item] = editStateShouldInspectOption[item];
      });

    };

    // 对比函数
    const compareStageFun = () => {

      if (searchStageShouldCheckForm.selectStageDate === "") {
        ElMessage.warning("请选择比对时间");
      } else {
        createNoInspectHistory(searchStageShouldCheckForm).then((res) => {
          console.log(res)
          // 跳转页面测试
          ElMessage.success("比对完成");
          router.push({name: "stageShouldCheckNoCheck"});
        })
      }

    }
    // 上传后刷新数据
    function uploadSuccess() {
      getStageShouldCheckTableFun();
    }
    // 获取待对比的数据
    const getStageShouldCheckTableFun = () => {
      // 获取请求数据
      getNoInspectHistoryData(query).then((res) => {
        console.log(res)
        stageShouldCheckTableData.value = res.data.records
        pageTotal.value = res.data.total;
      })
    }

    onMounted(() => {
      //
      getStageShouldCheckTableFun()
    });

    // 下载本页所需模板
    const DownloadStageTemplateFun = () => {
      DownloadStageTemplate()
    };

    const handleDelete = (index, row) => {
      // 二次确认删除
      ElMessageBox.confirm("确定要删除吗？", "提示", {
        type: "warning",
      })
          .then(() => {
            // row.idnumber 获取选择行的身份证
            deleteStageShouldCheckTable(row).then((res) => {
              if (res.code === 200) {
                ElMessage.success(res.msg);
                stageShouldCheckTableData.value.splice(index, 1);
                pageTotal.value -= 1
              }
            });
          })
          .catch(() => {
          });
    };

    // 上传弹窗
    const uploadVisible = ref(false)


    return {
      uploadVisible,
      headers,
      searchStageShouldCheckForm,
      query,
      editVisible,
      stageShouldCheckTableData,
      editStateShouldInspectOption,
      pageTotal,
      deleteStageShouldCheckTable,
      handlePageChange,
      handleDelete,
      handleEdit,
      saveEdit,
      getStageShouldCheckTableFun,
      compareStageFun,
      uploadSuccess,
      DownloadStageTemplateFun,
    }
  }

}
</script>

<style scoped>
.handle-box {
  margin-bottom: 20px;
}

.handle-select {
  width: 120px;
}

.handle-input {
  width: 300px;
  display: inline-block;
}

/*.table {*/
/*  width: 100%;*/
/*  font-size: 14px;*/
/*}*/

.red {
  color: #ff0000;
}

.mr10 {
  margin-right: 10px;
}

.ml10 {
  margin-left: 10px;
}

.mt10 {
  margin-top: 10px;
}

.table-td-thumb {
  display: block;
  margin: auto;
  width: 40px;
  height: 40px;
}

.handle-picker {
}

/*>>> .el-upload{*/
/*  width: 100%;*/
/*}*/

/*::v-deep(.el-upload--text) {*/
/*  width: 145px;*/
/*  height: 100%;*/
/*  border: none;*/
/*  text-align: left;*/
/*}*/
</style>