<template>
  <div>
    <!--    <div class="crumbs">-->
    <!--      <el-breadcrumb separator="/">-->
    <!--        <el-breadcrumb-item>-->
    <!--          <i class="el-icon-lx-cascades"></i> 基础表格-->
    <!--        </el-breadcrumb-item>-->
    <!--      </el-breadcrumb>-->
    <!--    </div>-->
    <div class="container">
      <div class="handle-box">
        <!--        <el-select v-model="query.address" placeholder="地址" class="handle-select mr10">-->
        <!--          <el-option key="1" label="广东省" value="广东省"></el-option>-->
        <!--          <el-option key="2" label="湖南省" value="湖南省"></el-option>-->
        <!--        </el-select>-->
        <div>
<!--                    <el-date-picker-->
<!--                        v-model="value1"-->
<!--                        type="date"-->
<!--                        placeholder="选择日期">-->
<!--                    </el-date-picker>    -->
<!--          <el-date-picker-->
<!--                        v-model="value1"-->
<!--                        type="date"-->
<!--                        placeholder="选择日期">-->
<!--                    </el-date-picker>-->
          <el-row :gutter="20">
            <el-col :span="8">
              <!--              上传-->
              <div>
                <el-upload
                    ref="uploadRef"
                    class="upload-demo"
                    action="https://jsonplaceholder.typicode.com/posts/"
                    :auto-upload="false"
                >
                  <el-button type="primary">文件上传</el-button>
                </el-upload>
              </div>

            </el-col>
            <el-col :span="8">
              <el-input v-model="query.name" placeholder="姓名" class="handle-input mr10"></el-input>
              <el-button type="primary" icon="el-icon-search" @click="handleSearch">搜索</el-button>
            </el-col>
            <el-col :span="8">
              <el-button style="float: right" type="primary" icon="el-icon-download" @click="handleSearch">导出
              </el-button>
            </el-col>
          </el-row>


        </div>

      </div>

      <el-table :data="tableData" border class="table" ref="multipleTable" header-cell-class-name="table-header">
        <el-table-column prop="id" label="身份证号" align="center"></el-table-column>
        <el-table-column prop="name" label="姓名"></el-table-column>
        <el-table-column label="所属">
          <template #default="scope">{{ scope.row.college }}</template>
        </el-table-column>
        <el-table-column label="身份" align="center">
          <template #default="scope">{{ scope.row.roles }}</template>
          <!--            <el-image :src="scope.row.roles" :preview-src-list="[scope.row.roles]">-->
          <!--            </el-image>-->
        </el-table-column>
        <el-table-column prop="reason" label="未检原因"></el-table-column>
        <!--        <el-table-column label="状态" align="center">-->
        <!--          <template #default="scope">-->
        <!--            <el-tag :type="-->
        <!--                                scope.row.state === '成功'-->
        <!--                                    ? 'success'-->
        <!--                                    : scope.row.state === '失败'-->
        <!--                                    ? 'danger'-->
        <!--                                    : ''-->
        <!--                            ">{{ scope.row.state }}-->
        <!--            </el-tag>-->
        <!--          </template>-->
        <!--        </el-table-column>-->

        <el-table-column prop="date" label="时间"></el-table-column>
        <el-table-column label="操作" width="180" align="center">
          <template #default="scope">
            <el-button type="text" icon="el-icon-edit" @click="handleEdit(scope.$index, scope.row)">编辑
            </el-button>
            <!--            <el-button type="text" icon="el-icon-delete" class="red"-->
            <!--                       @click="handleDelete(scope.$index, scope.row)">删除-->
            <!--            </el-button>-->
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination">
        <el-pagination background layout="total, prev, pager, next" :current-page="query.pageIndex"
                       :page-size="query.pageSize" :total="pageTotal"
                       @current-change="handlePageChange"></el-pagination>
      </div>
    </div>

    <!-- 编辑弹出框 -->
    <el-dialog title="编辑" v-model="editVisible" width="30%">
      <el-form label-width="100px">
        <el-form-item label="姓名">
          <el-input v-model="form.name"></el-input>
        </el-form-item>
        <el-form-item label="未检原因">
          <el-input v-model="form.reason"></el-input>
        </el-form-item>
        <el-form-item>
          <em class="mr10" style="font-style: normal;">是否参与明日核酸</em>
          <el-switch v-model="form.istomorrow">
          </el-switch>
        </el-form-item>
      </el-form>

      <template #footer>
                <span class="dialog-footer">
                    <el-button @click="editVisible = false">取 消</el-button>
                    <el-button type="primary" @click="saveEdit">确 定</el-button>
                </span>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import {ref, reactive} from "vue";
import {ElMessage, ElMessageBox} from "element-plus";
// import {fetchData} from "../api/index";


export default {
  name: "nodetected",
  setup() {
    const query = reactive({
      reason: "",
      name: "",
      college: "",
      roles: "", //身份，不用于鉴权
      istomorrow: "",
      pageIndex: 1,
      pageSize: 10,
    });
    const tableData = ref([]);
    const pageTotal = ref(0);
    const value1 = ref();



    // 查询操作
    const handleSearch = () => {
      query.pageIndex = 1;
      getData();
    };
    // 分页导航
    const handlePageChange = (val) => {
      query.pageIndex = val;
      getData();
    };

    // 删除操作
    const handleDelete = (index) => {
      // 二次确认删除
      ElMessageBox.confirm("确定要删除吗？", "提示", {
        type: "warning",
      })
          .then(() => {
            ElMessage.success("删除成功");
            tableData.value.splice(index, 1);
          })
          .catch(() => {
          });
    };

    // 表格编辑时弹窗和保存
    const editVisible = ref(false);
    let form = reactive({
      name: "",
      reason: "",
      istomorrow: "",
    });
    let idx = -1;
    const handleEdit = (index, row) => {
      idx = index;
      Object.keys(form).forEach((item) => {
        form[item] = row[item];
      });
      editVisible.value = true;
    };
    const saveEdit = () => {
      editVisible.value = false;
      ElMessage.success(`修改第 ${idx + 1} 行成功`);
      Object.keys(form).forEach((item) => {
        tableData.value[idx][item] = form[item];
      });
    };


    const uploadRef = ref()

    // const submitUpload = () => {
    //   uploadRef.value!.submit()
    // }


    return {
      query,
      tableData,
      pageTotal,
      editVisible,
      form,
      value1,
      //上传组件
      uploadRef,

      handleSearch,
      handlePageChange,
      handleDelete,
      handleEdit,
      saveEdit,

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

.table {
  width: 100%;
  font-size: 14px;
}

.red {
  color: #ff0000;
}

.mr10 {
  margin-right: 10px;
}

.ml10 {
  margin-left: 10px;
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


::v-deep(.el-upload--text) {
  width: 98px;
  height: 100%;
  border: none;
  text-align: left;
}


</style>