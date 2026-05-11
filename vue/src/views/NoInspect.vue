<template>
  <div>
    <div class="container">
      <el-row :gutter="20">
        <el-col :span="4"></el-col>
        <el-col :span="16" style="text-align: center;display:block;">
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
        <el-col :span="4">
          <el-button
              style="float: right"
              type="primary"
              icon="el-icon-download"
              @click="DownloadNoInspectionReportFun"
          >下载报告
          </el-button
          >
        </el-col>
      </el-row>

      <el-table
          :data="shouldInspectTableData"
          stripe
          border
          class="table"
          ref="multipleTable"
          header-cell-class-name="table-header"
          style="width: 100%"
      >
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
            align="center"
        ></el-table-column>
        <el-table-column
            prop="campus"
            label="所在校区"
            align="center"
        ></el-table-column>
        <!--        <el-table-column label="所在校区" align="center">-->
        <!--          <template #default="scope">{{ scope.row.college }}</template>-->
        <!--        </el-table-column>-->
        <el-table-column label="人员类别" align="center">
          <template #default="scope">{{ scope.row.identity }}</template>
        </el-table-column>
        <el-table-column
            prop="reason"
            label="未检原因"
            align="center"
        ></el-table-column>
        <el-table-column
            prop="note"
            label="备注"
            align="center"
        ></el-table-column>

        <el-table-column
            width="100"
            prop="isSchool"
            label="是否校外检测"
            align="center"
        >
          <template #default="scope">{{ scope.row.isSchool === '是' ? "是" : "否" }}</template>
        </el-table-column>

        <el-table-column label="是否次日补检" align="center" width="100">
          <template #default="scope">{{ scope.row.isTomorrow === '是' ? "是" : "否" }}</template>
        </el-table-column>

        <el-table-column label="操作" width="100" fixed="right" align="center">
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
        <el-form-item label="所在校区">
          <el-input v-model="editShouldInspectOption.campus"></el-input>
        </el-form-item>
        <el-form-item label="人员类别">
          <el-input v-model="editShouldInspectOption.identity"></el-input>
        </el-form-item>
        <el-form-item label="未检原因">
          <el-input v-model="editShouldInspectOption.reason"></el-input>
        </el-form-item>
        <el-form-item label="是否校外检测">
          <el-select
              v-model="editShouldInspectOption.isSchool"
              class="m-2"
              placeholder="否"
          >
            <el-option
                v-for="item in isOutSchoolOptions"
                :key="item.value"
                :label="item.label"
                :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="是否次日补检">
          <el-select
              v-model="editShouldInspectOption.isTomorrow"
              class="m-2"
              placeholder="是"
          >
            <el-option
                v-for="item in isTomorrowOptions"
                :key="item.value"
                :label="item.label"
                :value="item.value"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="editVisible = false">取 消</el-button>
          <el-button type="primary" @click="saveEdit(editShouldInspectOption)">确 定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import {onActivated, onMounted, reactive, ref} from "vue";
import {ElMessage, ElMessageBox} from "element-plus";
import {
  getNoInspectFormDataByIdNumber,
  getNoInspectTableData,
  deleteShouldInspectByIdnumber,
  editSaveNoInspect,
} from "../api/noIspect";
import {DownloadNoInspectionReport} from "../api/download";
import router from "../router";

export default {
  name: "noinspect",
  setup() {

    onActivated(()=>{
      getData();
    })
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
    const value1 = ref();
    // 搜索框数据
    const searchShouldInspectForm = reactive({
      idNumber: "",
    });
    // 表格编辑时弹窗和保存
    const editVisible = ref(false);
    const isOutSchoolOptions = reactive([
      {
        value: "是",
        label: "是",
      },
      {
        value: "否",
        label: "否",
      },
    ]);
    const isTomorrowOptions = reactive([
      {
        value: "是",
        label: "是",
      },
      {
        value: "否",
        label: "否",
      },
    ]);
    // 获取数据
    const getData = () => {
      getNoInspectTableData(query).then((res) => {
        shouldInspectTableData.value = res.data.records;
        pageTotal.value = res.data.total;
      });
    };
    getData();
    // 删除操作
    const handleDelete = (index, row) => {
      // 二次确认删除
      ElMessageBox.confirm("确定要删除吗？", "提示", {
        type: "warning",
      })
          .then(() => {
            // row.idnumber 获取选择行的身份证
            deleteShouldInspectByIdnumber(row).then((res) => {
              if (res.code == 200) {
                ElMessage.success(res.msg);
                shouldInspectTableData.value.splice(index, 1);
              }
            });
          })
          .catch(() => {
          });
    };
    // 分页导航
    const handlePageChange = (val) => {
      query.currentPage = val;
      query.pageSize = 9;
      getData();
    };
    const editShouldInspectOption = reactive({
      id: "",
      idNumber: "",
      grade: "",
      studentId: "",
      phone: "",
      campus: "",
      name: "",
      department: "",
      identity: "",
      reason: "",
      isTomorrow: "",
      isSchool: "",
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

      // 修改完了也需要发请求

      // console.log(editShouldInspectOption)
      editSaveNoInspect(editShouldInspectOption).then(
          (res) => {
            // 返回值是 200 成功
            // shouldInspectTableData.value = res.data;
          },
      );

      Object.keys(editShouldInspectOption).forEach((item) => {
        shouldInspectTableData.value[idx][item] = editShouldInspectOption[item];
      });
    };


    // 搜索提交
    const onSearch = () => {
      getNoInspectFormDataByIdNumber(searchShouldInspectForm).then(
          (res) => {
            if(res.data.records[0]===null){
              console.log("空空空")
              ElMessage.warning("没有查找到数据");
              shouldInspectTableData.value = null
            }else{
              shouldInspectTableData.value = res.data.records;
            }
            pageTotal.value = res.data.total;
          }
      );
    };

    const downloadType = reactive({
      status: "未检",
    });
    // 下载报告
    const DownloadNoInspectionReportFun = () => {
      DownloadNoInspectionReport(downloadType)
    }


    return {
      query,
      shouldInspectTableData,
      pageTotal,
      editVisible,
      editShouldInspectOption,
      value1,
      // uploadRef,
      searchShouldInspectForm,
      // handleSearch,
      handlePageChange,
      isTomorrowOptions,
      isOutSchoolOptions,
      handleDelete,
      handleEdit,
      saveEdit,
      onSearch,
      DownloadNoInspectionReportFun,
      downloadType,
    };
  },
};
</script>

<style scoped>
/*.table {*/
/*  width: 100%;*/
/*  font-size: 14px;*/
/*}*/

.red {
  color: #ff0000;
}

/*>>> .el-upload{*/
/*  width: 100%;*/
/*}*/

/*::v-deep(.el-upload--text) {*/
/*  width: 98px;*/
/*  height: 100%;*/
/*  border: none;*/
/*  text-align: left;*/
/*}*/
</style>