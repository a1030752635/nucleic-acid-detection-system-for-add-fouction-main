<template>
  <div>
    <div class="container">
      <el-row :gutter="20">
        <el-col :span="4">
          <el-button
              type="primary"
              icon="el-icon-upload2"
              @click="uploadVisible = true"
          >上传应检名单
          </el-button>
        </el-col>
        <el-col :span="10" style="text-align: right;display:block;">
          <el-form
              :inline="true"
              :model="searchShouldInspectForm"
              class="demo-form-inline"
          >
            <el-form-item>
              <el-input
                  v-model="searchShouldInspectForm.idNumber"
                  placeholder="请输入身份证号"
              />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" icon="el-icon-search" @click="onSearch"
              >搜索
              </el-button>
            </el-form-item>
          </el-form>
        </el-col>
        <el-col :span="10" style="text-align: right;display:block;">
          <el-button
              class="rightAndPadding"
              type="primary"
              icon="el-icon-refresh-right"
              @click="informationVerificationFun"
          >核查日检信息
          </el-button>
          <el-button

              class="rightAndPadding"
              type="primary"
              icon="el-icon-download"
              @click="DownloadShouldInspectionReportFun"
          >导出应检名单
          </el-button>
          <el-button

              class="rightAndPadding"
              type="danger"
              icon="el-icon-delete"
              @click="uploadDeleteTwice"
          >清空上传数据
          </el-button>

        </el-col>
      </el-row>

      <el-table
          :data="shouldInspectTableData"
          border
          stripe
          class="mt10"
          ref="multipleTable"
      >
        <!--        <el-table-column-->
        <!--            prop="id"-->
        <!--            label="序号"-->
        <!--            align="center"-->
        <!--        ></el-table-column>-->
        <el-table-column
            fixed
            width="120"
            prop="name"
            label="姓名"
            align="center"
        ></el-table-column>
        <el-table-column
            width="170"
            prop="department"
            label="单位"
            align="center"
        ></el-table-column>

        <el-table-column
            width="120"
            prop="grade"
            label="班级"
            align="center"
        ></el-table-column>
        <el-table-column
            width="120"
            prop="studentId"
            label="学号"
            align="center"
        ></el-table-column>
        <el-table-column
            width="120"
            prop="atime"
            label="应检时间"
            align="center"
        ></el-table-column>
        <el-table-column
            width="170px"
            prop="idNumber"
            label="身份证号"
            align="center"
        ></el-table-column>
        <el-table-column
            width="120"
            prop="phone"
            label="联系电话"
            align="center">
          <!--          <template #default="scope">{{ scope.row.phone }}</template>-->
        </el-table-column>
        <el-table-column
            prop="campus"
            label="校区"
            align="center"
        ></el-table-column>
        <el-table-column
            label="人员类别"
            align="center"
            prop="identity">
          <template #default="scope">{{ scope.row.identity }}</template>
        </el-table-column>
        <el-table-column
            prop="note"
            label="备注"
            align="center"
        ></el-table-column>
        <el-table-column label="操作" fixed="right" width="150" align="center">
          <template #default="scope">
            <el-button
                type="text"
                icon="el-icon-edit"
                @click="handleEdit(scope.$index, scope.row)"
            >编辑
            </el-button>
            <el-button
                type="text"
                icon="el-icon-delete"
                class="red"
                @click="handleDelete(scope.$index, scope.row)"
            >删除
            </el-button>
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
          <el-input v-model="editShouldInspectOption.department"></el-input>
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="editShouldInspectOption.name"></el-input>
        </el-form-item>
        <el-form-item label="班级">
          <el-input v-model="editShouldInspectOption.grade"></el-input>
        </el-form-item>
        <el-form-item label="学号">
          <el-input v-model="editShouldInspectOption.studentId"></el-input>
        </el-form-item>
        <el-form-item label="身份证号">
          <el-input v-model="editShouldInspectOption.idNumber"></el-input>
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="editShouldInspectOption.phone"></el-input>
        </el-form-item>
        <el-form-item label="校区">
          <el-input v-model="editShouldInspectOption.campus"></el-input>
        </el-form-item>
        <el-form-item label="人员类别">
          <el-input v-model="editShouldInspectOption.identity"></el-input>
        </el-form-item>
      </el-form>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="editVisible = false">取 消</el-button>
          <el-button type="primary" @click="saveEdit(editShouldInspectOption)">确 定</el-button>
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
          action="/api/uploadShouldCheckToday"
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
                  @click="DownloadShouldInspectionTemplateFun"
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
  getShouldInspectFormDataByIdnumber,
  getShouldInspectTableData,
  deleteShouldInspectByIdnumber, editSaveNoInspect, informationVerification,
  deleteErrorInspect,
} from "../api/shouldInspect";
import {DownloadShouldInspectionReport, DownloadShouldInspectionTemplate} from "../api/download";
import router from "../router";

export default {
  name: "shouldinspect",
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
    const shouldInspectTableData = ref([]);
    const pageTotal = ref(0);

    // 清空今日上传数据
    const deleteUploadFile = () => {
      ElMessage.success("今日上传已清空，请重新上传！");
      deleteErrorInspect().then(
          () => {
            getShouldInspectonMount();
          }
      );
    }

    function uploadSuccess() {
      getShouldInspectonMount();
    }

    // 上传弹窗
    const uploadVisible = ref(false)


    // 上传文件带上请求头
    const headers = {
      department: "Bearer " + (encodeURIComponent(localStorage.department) || ""),
    }

    // 搜索框数据
    const searchShouldInspectForm = reactive({
      idNumber: "",
    });
    // 搜索提交
    const onSearch = () => {
      getShouldInspectFormDataByIdnumber(searchShouldInspectForm).then(
          (res) => {
            // if(res.data.total === 0){
            if (res.data.records[0] === null) {
              ElMessage.warning("没有查找到数据");
              shouldInspectTableData.value = null
            } else {
              shouldInspectTableData.value = res.data.records;
            }
            pageTotal.value = res.data.total;
          }
      );
    };
    // // 获取应检表数据
    const getShouldInspectonMount = async () => {
      getShouldInspectTableData(query).then((res) => {
        shouldInspectTableData.value = res.data.records;
        pageTotal.value = res.data.total;
      });
    };
    onMounted(() => {
      getShouldInspectonMount()
    });
    // 分页导航
    const handlePageChange = (val) => {
      query.currentPage = val;
      query.pageSize = 9;
      getShouldInspectonMount();
    };

    const handleDelete = (index, row) => {
      // 二次确认删除
      ElMessageBox.confirm("确定要删除吗？", "提示", {
        type: "warning",
      })
          .then(() => {
            // row.idnumber 获取选择行的身份证
            deleteShouldInspectByIdnumber(row).then((res) => {
              if (res.code === 200) {
                ElMessage.success(res.msg);
                shouldInspectTableData.value.splice(index, 1);
                pageTotal.value -= 1;
              }
            });
          })
          .catch(() => {
          });
    };
    // 表格编辑时弹窗和保存
    const editVisible = ref(false);
    let editShouldInspectOption = reactive({
      id: "",
      idNumber: "",
      studentId: "",
      name: "",
      department: "",
      identity: "",
      reason: "",
      date: "",
      grade: "",
      phone: "",
      campus: "",
    });
    let idx = -1;
    const handleEdit = (index, row) => {
      idx = index;
      Object.keys(editShouldInspectOption).forEach((item) => {
        editShouldInspectOption[item] = row[item];
      });
      editVisible.value = true;
    };
    const saveEdit = (editShouldInspectOption) => {
      editVisible.value = false;
      // ElMessage.success(`修改第 ${idx + 1} 行成功`);
      ElMessage.success(`修改成功`);
      editSaveNoInspect(editShouldInspectOption).then(
          (res) => {
            // 返回值是 200 成功
          }
      );

      Object.keys(editShouldInspectOption).forEach((item) => {
        shouldInspectTableData.value[idx][item] = editShouldInspectOption[item];
      });
    };

    // 下载报告
    const DownloadShouldInspectionReportFun = () => {
      DownloadShouldInspectionReport()
    };

    // 下载本页所需模板
    const DownloadShouldInspectionTemplateFun = () => {
      DownloadShouldInspectionTemplate()
    };

    // 信息比对核查
    const informationVerificationFun = () => {
      informationVerification().then(
          (res) => {
            if (res.code === 200) {
              ElMessage.success("比对成功")
              router.push({name: "noinspect"});
            } else {
              ElMessage.warning(res.msg)
            }
          }
      );

    };


    // 清空今日上传二次删除
    const uploadDeleteTwice = () => {
      ElMessageBox.confirm("确定要删除吗？", "提示", {
        type: "warning",
      })
          .then(() => {
            deleteUploadFile()
          })
          .catch(() => {
            // catch error
          })
    }


    return {
      uploadDeleteTwice,
      uploadVisible,
      headers,
      query,
      shouldInspectTableData,
      pageTotal,
      editVisible,
      editShouldInspectOption,
      searchShouldInspectForm,
      handlePageChange,
      handleDelete,
      handleEdit,
      saveEdit,
      onSearch,
      deleteUploadFile,
      DownloadShouldInspectionReportFun,
      informationVerificationFun,
      uploadSuccess,
      DownloadShouldInspectionTemplateFun,
    };
  },
};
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

.red {
  color: #ff0000;
}

.mr10 {
  margin-right: 10px;
}

.rightAndPadding {
  /*float: right;*/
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
/*  width: 121px;*/
/*  height: 100%;*/
/*  border: none;*/
/*  text-align: left;*/
/*}*/
</style>