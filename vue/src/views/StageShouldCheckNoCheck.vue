<template>
  <div>
    <div class="container">
      <el-row :gutter="20" class="handle-box">
        <el-col :span="4"></el-col>
        <el-col :span="16" style="text-align: center;display:block;">
          <el-form :inline="true" :model="stageShouldCheckNoCheckFormData" class="demo-form-inline">
            <el-form-item label="身份证号查询">
              <el-input v-model="stageShouldCheckNoCheckFormData.idNumber" placeholder="请输入身份证号"/>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" icon="el-icon-search" @click="searchStageShouldCheckNocheck">搜索</el-button>
            </el-form-item>
          </el-form>
        </el-col>
        <el-col :span="4">
          <el-button
              style="float: right"
              type="primary"
              icon="el-icon-download"
              @click="downloadBatchCheckReportFun"
          >下载阶段对比情况
          </el-button
          >
        </el-col>
      </el-row>

      <el-table
          :data="stageShouldCheckNoCheckTableData"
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
        <!--        <el-table-column prop="muser" label="操作人" align="center"/>-->
        <el-table-column label="操作" fixed="right" width="80" align="center">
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
    <el-dialog title="编辑" v-model="editVisible" width="40%">
      <el-form label-width="130px">
        <el-form-item label="单位">
          <el-input v-model="editStageShouldCheckNoCheckTableOption.department"></el-input>
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="editStageShouldCheckNoCheckTableOption.name"></el-input>
        </el-form-item>
        <el-form-item label="班级">
          <el-input v-model="editStageShouldCheckNoCheckTableOption.grade"></el-input>
        </el-form-item>
        <el-form-item label="学号">
          <el-input v-model="editStageShouldCheckNoCheckTableOption.studentId"></el-input>
        </el-form-item>
        <el-form-item label="身份证号">
          <el-input v-model="editStageShouldCheckNoCheckTableOption.idNumber"></el-input>
        </el-form-item>
        <el-form-item label="联系方式">
          <el-input v-model="editStageShouldCheckNoCheckTableOption.phone"></el-input>
        </el-form-item>
        <el-form-item label="所在校区">
          <el-input v-model="editStageShouldCheckNoCheckTableOption.campus"></el-input>
        </el-form-item>
        <el-form-item label="人员类别">
          <el-input v-model="editStageShouldCheckNoCheckTableOption.identity"></el-input>
        </el-form-item>
        <!--        <el-form-item label="校内核酸检测次数">-->
        <!--          <el-input disabled v-model="editStageShouldCheckNoCheckTableOption.incount"></el-input>-->
        <!--        </el-form-item>-->
        <!--        <el-form-item label="校外核酸检测次数">-->
        <!--          <el-input disabled v-model="editStageShouldCheckNoCheckTableOption.outcount"></el-input>-->
        <!--        </el-form-item>-->

        <el-form-item
            v-for="(item, index) in editStageShouldCheckNoCheckTableOption.datesAndReasons"
            :prop="'datesAndReasons.' + index + '.date'"
            :label="'校外检测 ' + (index+1)"
        >
          <el-date-picker
              v-model="item.date"
              value-format="YYYY-MM-DD"
              type="date"
              placeholder="选择校外检测日期"
          />
          <el-input
              style="margin-top: 7px"
              v-model="item.reason"
              placeholder="输入校外检测信息"
          ></el-input>

        </el-form-item>


        <el-form-item>
          <el-button
              @click="addDate"
              icon="el-icon-plus"
          >新增校外检测时间
          </el-button>
          <el-button
              @click="removeDate"
              icon="el-icon-delete"
              class="red"
          >删除校外检测时间
          </el-button>
        </el-form-item>

        <!--        <el-form-item label="校外核酸检测说明">-->
        <!--          <el-input v-model="editStageShouldCheckNoCheckTableOption.reason"></el-input>-->
        <!--        </el-form-item>-->
        <!--        <el-form-item label="核酸检测总次数">-->
        <!--          <el-input disabled v-model="editStageShouldCheckNoCheckTableOption.allcount"></el-input>-->
        <!--        </el-form-item>-->

      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="editVisible = false">取 消</el-button>
          <el-button type="primary" @click="saveEdit(editStageShouldCheckNoCheckTableOption)">确 定</el-button>
        </span>
      </template>
    </el-dialog>

  </div>
</template>


<script>
import {onActivated, onMounted, reactive, ref} from "vue";
// import {getSearchFormData} from "../api/inspected";

import {getNoInspectHistoryData} from "../api/stageShouldCheckNoCheck";
import {ElMessage, ElMessageBox} from "element-plus";
import {downloadBatchCheckReport} from "../api/download";
import {updateStateShouldNoCheckById, getNoInspectHistoryByIdNumber} from "../api/stageShouldCheckNoCheck";
import router from "../router";

export default {
  name: "stageShouldCheckNoCheck",

  setup() {
    onActivated(()=>{
      getStageShouldCheckNoCheckTableDataFun();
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
    // 分页
    const query = reactive({
      currentPage: 1,
      pageSize: 9,
    });
    // 分页导航
    const handlePageChange = (val) => {
      query.currentPage = val;
      query.pageSize = 9
      getStageShouldCheckNoCheckTableDataFun()
    };
    const stageShouldCheckNoCheckTableData = ref([])

    // 总条数
    const pageTotal = ref(0);


    // 获取表格数据
    const getStageShouldCheckNoCheckTableDataFun = () => {
      getNoInspectHistoryData(query).then((res) => {
        stageShouldCheckNoCheckTableData.value = res.data.records
        pageTotal.value = res.data.total
      })
    }

    // 下载报告
    const downloadBatchCheckReportFun = () => {
      downloadBatchCheckReport()
    }

    onMounted(() => {
      getStageShouldCheckNoCheckTableDataFun()
    })

    // 搜索框
    const stageShouldCheckNoCheckFormData = reactive({
      idNumber: ""
    })
    // 搜索提交
    const searchStageShouldCheckNocheck = () => {
      getNoInspectHistoryByIdNumber(stageShouldCheckNoCheckFormData).then((res) => {
        // if(res.data.total === 0){
        if(res.data.records === null){
          ElMessage.warning("没有查找到数据");
          stageShouldCheckNoCheckTableData.value = null
        }else{
          stageShouldCheckNoCheckTableData.value = res.data.records;
        }
        pageTotal.value = res.data.total;
      })
    }

    // 表格编辑时弹窗和保存
    const editVisible = ref(false);

    // const removeDate = (date) => {
    //   console.log(date)
    //   const index = editStageShouldCheckNoCheckTableOption.dates.indexOf(date);
    //   if (index !== -1) {
    //     editStageShouldCheckNoCheckTableOption.dates.splice(index, 1)
    //     editStageShouldCheckNoCheckTableOption.reasons.splice(index, 1)
    //   }
    // }

    const removeDate = () => {
      const index = editStageShouldCheckNoCheckTableOption.datesAndReasons.length - 1;
      if (index !== -1) {
        editStageShouldCheckNoCheckTableOption.datesAndReasons.splice(index, 1)
      }
    }

    const addDate = () => {
      if (editStageShouldCheckNoCheckTableOption.datesAndReasons === undefined) {
        editStageShouldCheckNoCheckTableOption.datesAndReasons = []
      }
      editStageShouldCheckNoCheckTableOption.datesAndReasons.push({
        date: "",
        reason: "",
      });
    }

    // 弹出框
    let editStageShouldCheckNoCheckTableOption = reactive({
      id: "",
      department: "",
      name: "",
      grade: "",
      studentId: "",
      idNumber: "",
      phone: "",
      campus: "",
      identity: "",
      incount: "",
      outcount: "",
      reason: "",
      allcount: "",
      datesAndReasons: [{
        date: "",
        reason: "",
      }]
    });
    let idx = -1;
    const handleEdit = (index, row) => {
      idx = index;
      Object.keys(editStageShouldCheckNoCheckTableOption).forEach((item) => {
        editStageShouldCheckNoCheckTableOption[item] = row[item];
      });
      editVisible.value = true;
    };

    const saveEdit = (editStageShouldCheckNoCheckTableOption) => {
      editVisible.value = false;
      // ElMessage.success(`修改第 ${idx + 1} 行成功`);
      ElMessage.success(`修改成功`);
      updateStateShouldNoCheckById(editStageShouldCheckNoCheckTableOption).then(
          () => {
            getStageShouldCheckNoCheckTableDataFun()
          }
      );

      Object.keys(editStageShouldCheckNoCheckTableOption).forEach((item) => {
        stageShouldCheckNoCheckTableData.value[idx][item] = editStageShouldCheckNoCheckTableOption[item];
      });

    };

    // const handleDelete = (index, row) => {
    //   // 二次确认删除
    //   ElMessageBox.confirm("确定要删除吗？", "提示", {
    //     type: "warning",
    //   })
    //   // .then(() => {
    //   //   // row.idnumber 获取选择行的身份证
    //   //   deleteStageShouldCheckTable(row).then((res) => {
    //   //     if (res.code === 200) {
    //   //       ElMessage.success(res.msg);
    //   //       stageShouldCheckNoCheckTableData.value.splice(index, 1);
    //   //       pageTotal.value -= 1
    //   //     }
    //   //   });
    //   // })
    //   // .catch(() => {
    //   // });
    // };


    return {
      query,
      stageShouldCheckNoCheckFormData,
      stageShouldCheckNoCheckTableData,
      pageTotal,
      editStageShouldCheckNoCheckTableOption,
      editVisible,
      searchStageShouldCheckNocheck,
      handlePageChange,
      getStageShouldCheckNoCheckTableDataFun,
      handleEdit,
      saveEdit,
      // handleDelete,
      downloadBatchCheckReportFun,
      removeDate,
      addDate,
    }
  }
}
</script>

<style scoped>
/*.handle-box {*/
/*  margin-bottom: 20px;*/
/*}*/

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
</style>