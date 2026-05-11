<template>

  <div class="container">
    <el-row :gutter="20">
      <el-col :span="8">
        <el-form-item>
          <!-- 日期选择器 -->
          <div class="block">
            <span class="demonstration">选择日期: </span>
            <el-date-picker
                v-model="value1"
                type="daterange"
                range-separator="至"
                start-placeholder="开始日期"
                end-placeholder="结束日期">
            </el-date-picker>
          </div>
        </el-form-item>
      </el-col>
      <el-col :span="8">

        <el-upload
            class="upload-demo"
            action="/api/uploadShouldCheckToday"
            :limit="1"
            accept=".xls,.xlsx"
            :before-remove="deleteUploadFile"
        >
          <el-button type="primary">上传应检名单</el-button>
        </el-upload>

<!--        <el-upload-->
<!--            ref="uploadTestRef"-->
<!--            class="upload-demo"-->
<!--            accept=".xls,.xlsx"-->
<!--            action="https://jsonplaceholder.typicode.com/posts/"-->

<!--            :before-upload="changeExcel"-->
<!--        >-->
<!--          <el-button type="primary">上传人员名单</el-button>-->
<!--        </el-upload>-->

      </el-col>
      <el-col :span="6">

        <el-form-item>
          <el-button type="primary" icon="el-icon-search" @click="onSearch"
          >开始查询
          </el-button>
        </el-form-item>

        <!--          <div class="export-excel-bg">-->
        <!--            <el-button @click="exportBtn">导出Excel</el-button>-->
        <!--          </div>-->

        <!--          <input-->
        <!--              type="file"-->
        <!--              accept=".xls,.xlsx"-->
        <!--              class="upload-file"-->
        <!--              @change="changeExcel($event)"-->
        <!--              style="float: right"-->
        <!--          />-->
      </el-col>
      <el-col :span="2">

        <el-upload
            class="upload-demo"
            action="https://jsonplaceholder.typicode.com/posts/"
            :limit="1"
            accept=".xls,.xlsx"
            :before-upload="changeExcel"
            :before-remove="deleteUploadFile"

        >
          <el-button type="primary">导出数据</el-button>
          <!--            <template #tip>-->
          <!--              <div class="el-upload__tip">-->
          <!--                jpg/png files with a size less than 500KB.-->
          <!--              </div>-->
          <!--            </template>-->
        </el-upload>

      </el-col>
    </el-row>

    <el-table
        :data="shouldInspectTableData"
        border
        class="table"
        ref="multipleTable"
        header-cell-class-name="table-header"
    >
<!--      <el-table-column-->
<!--          prop="idnumber"-->
<!--          label="序号"-->
<!--          align="center"-->
<!--      ></el-table-column>-->
      <el-table-column
          prop="idnumber"
          label="单位"
          align="center"
      ></el-table-column>
      <el-table-column
          prop="name"
          label="姓名"
          align="center"
      ></el-table-column>
      <el-table-column
          prop="name"
          label="班级"
          align="center"
      ></el-table-column>
      <el-table-column
          prop="name"
          label="学号"
          align="center"
      ></el-table-column>
      <el-table-column
          prop="idnumber"
          label="身份证号"
          align="center"
      ></el-table-column>
      <el-table-column
          prop="idnumber"
          label="联系电话"
          align="center"
      ></el-table-column>
      <el-table-column label="所在校区" align="center">
        <template #default="scope">{{ scope.row.college }}</template>
      </el-table-column>
      <el-table-column label="人员类别（身份）" align="center">
        <template #default="scope">{{ scope.row.roles }}</template>
        <!--            <el-image :src="scope.row.roles" :preview-src-list="[scope.row.roles]">-->
        <!--            </el-image>-->
      </el-table-column>
      <!--        <el-table-column prop="reason" label="未检原因"></el-table-column>-->
      <el-table-column
          prop="idnumber"
          label="校内核酸检测次数"
          align="center"
      ></el-table-column>
      <el-table-column
          prop="idnumber"
          label="校外核酸检测次数"
          align="center"
      ></el-table-column>
      <el-table-column
          prop="idnumber"
          label="校外核酸检测说明"
          align="center"
      ></el-table-column>
      <el-table-column
          prop="idnumber"
          label="核酸检测总次数"
          align="center"
      ></el-table-column>
      <el-table-column
          prop="idnumber"
          label="操作人"
          align="center"
      ></el-table-column>
<!--      <el-table-column-->
<!--          prop="date"-->
<!--          label="时间"-->
<!--          align="center"-->
<!--          :formatter="dateFormat"-->
<!--      ></el-table-column>-->
<!--      <el-table-column label="操作" align="center">-->
<!--        <template #default="scope">-->
<!--          <el-button-->
<!--              type="text"-->
<!--              icon="el-icon-edit"-->
<!--              @click="handleEdit(scope.$index, scope.row)"-->
<!--          >编辑-->
<!--          </el-button>-->
<!--          <el-button-->
<!--              type="text"-->
<!--              icon="el-icon-delete"-->
<!--              class="red"-->
<!--              @click="handleDelete(scope.$index, scope.row)"-->
<!--          >删除-->
<!--          </el-button>-->
<!--        </template>-->
<!--      </el-table-column>-->
    </el-table>

    <div class="pagination">
      <el-pagination
          background
          layout="total, prev, pager, next"
          :current-page="query.pageIndex"
          :page-size="query.pageSize"
          :total="pageTotal"
          @current-change="handlePageChange"
      ></el-pagination>
    </div>


    <!-- 编辑弹出框 -->
    <el-dialog title="编辑" v-model="editVisible" width="30%">
      <el-form label-width="100px">
        <el-form-item label="姓名">
          <el-input v-model="editShouldInspectOption.name"></el-input>
        </el-form-item>
        <el-form-item label="身份证号">
          <el-input v-model="editShouldInspectOption.idnumber"></el-input>
        </el-form-item>
        <el-form-item label="所属">
          <el-input v-model="editShouldInspectOption.college"></el-input>
        </el-form-item>
        <el-form-item label="身份">
          <el-input v-model="editShouldInspectOption.roles"></el-input>
        </el-form-item>
        <el-form-item label="时间">
          <el-date-picker
              v-model="editShouldInspectOption.date"
              value-format="YYYY-MM-DD"
              type="date"
              placeholder="Pick a day"
          />
          <!--          <el-input v-model="" ></el-input>-->
        </el-form-item>

        <!--        <el-form-item label="未检原因">-->
        <!--          <el-input v-model="editShouldInspectOption.reason"></el-input>-->
        <!--        </el-form-item>-->
        <!--        <el-form-item>-->
        <!--          <em class="mr10" style="font-style: normal;">是否参与明日核酸</em>-->
        <!--          <el-switch v-model="editShouldInspectOption.istomorrow"></el-switch>-->
        <!--        </el-form-item>-->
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
import {reactive, ref} from "vue";
import {ElMessage, ElMessageBox} from "element-plus";
import {
  getShouldInspectFormDataByIdnumber,
  getShouldInspectTableData,
  deleteShouldInspectByIdnumber,
} from "../api/shouldInspect";
import * as XLSX from "xlsx";
import moment from "moment";

export default {
  name: "test",
  setup() {

    const query = reactive({
      pageIndex: 1,
      pageSize: 10,
    });
    const shouldInspectTableData = ref([]);
    const pageTotal = ref(0);
    const value1 = ref();

    function changeExcel(files) {
      // const files = e.target.files;
      console.log("12313")
      console.log(files)
      console.log(typeof files)
      if (files.length <= 0) {
        return false;
      } else if (!/\.(xls|xlsx)$/.test(files.name.toLowerCase())) {
        console.log("上传格式不正确，请上传xls或者xlsx格式");
        return false;
      }
      // 读取表格
      const fileReader = new FileReader();
      fileReader.onload = (ev) => {
        const workbook = XLSX.read(ev.target.result, {
          type: "binary",
          cellDates: true,
        });
        const wsname = workbook.SheetNames[0];
        const ws = XLSX.utils.sheet_to_json(workbook.Sheets[wsname]);

        // ...对数据进行自己需要的操作
        dealExcel(ws);
        shouldInspectTableData.value = ws;
        console.log("ws:", ws); // 转换成json的数据console.log("ws:", ws); // 转换成json的数据
      };
      fileReader.readAsBinaryString(files);
    }

    function dealExcel(ws) {
      let keymap = {
        // 我们要转换的开头
        身份证: "idnumber",
        姓名: "name",
        学院: "college",
        身份: "roles",
        检测日期: "date",
      };
      ws.forEach((sourceObj) => {
        Object.keys(sourceObj).map((keys) => {
          let newKey = keymap[keys];
          if (newKey) {
            sourceObj[newKey] = sourceObj[keys];
            delete sourceObj[keys];
          }
        });
      });
      shouldInspectTableData.value = ws;
      // testSendFunction(ws);
    }

    // 页面时间格式化
    function dateFormat(row, column) {
      let date = row[column.property];
      if (date === undefined || date === null || date === "") {
        return "";
      }
      //非时间格式问题  返回Invalid date
      let retFormat = moment(date).format("YYYY-MM-DD");
      if (retFormat === "Invalid date") {
        return retFormat;
      }
      return moment(date).add(1, "days").format("YYYY-MM-DD");
    }


    // 搜索框数据
    const searchShouldInspectForm = reactive({
      idnumber: "",
    });
    // 搜索提交
    const onSearch = () => {
      // console.log(searchFormData14);
      getShouldInspectFormDataByIdnumber(searchShouldInspectForm).then(
          (res) => {
            console.log(res);
            shouldInspectTableData.value = res;
          }
      );
    };

    // 获取应检表格数据
    getShouldInspectTableData().then((res) => {
      shouldInspectTableData.value = res;
    });
    // getShouldInspectTableData();

    // // 获取表格数据
    // const getData = () => {
    //   // fetchData(query).then((res) => {
    //   //   shouldInspectTableData.value = res.list;
    //   //   pageTotal.value = res.pageTotal || 50;
    //   // });
    // };
    // getData();

    // // 查询操作
    // const handleSearch = () => {
    //   query.pageIndex = 1;
    //   getData();
    // };
    // 分页导航
    // const handlePageChange = (val) => {
    //   query.pageIndex = val;
    //   getData();
    // };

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

    // 表格编辑时弹窗和保存
    const editVisible = ref(false);
    let editShouldInspectOption = reactive({
      idnumber: "",
      name: "",
      college: "",
      roles: "",
      reason: "",
      date: "",
    });
    let idx = -1;
    const handleEdit = (index, row) => {
      idx = index;
      Object.keys(editShouldInspectOption).forEach((item) => {
        editShouldInspectOption[item] = row[item];
      });
      editVisible.value = true;
    };
    const saveEdit = () => {
      editVisible.value = false;
      // ElMessage.success(`修改第 ${idx + 1} 行成功`);
      ElMessage.success(`修改成功`);
      Object.keys(editShouldInspectOption).forEach((item) => {
        shouldInspectTableData.value[idx][item] = editShouldInspectOption[item];
      });
    };

    const uploadTestRef = ref()

    const submitUpload = () => {
      uploadTestRef.value.submit()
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
      // handlePageChange,
      handleDelete,
      handleEdit,
      saveEdit,
      onSearch,
      changeExcel,
      dateFormat,
      submitUpload,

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


.upload_reveal {
  display: inline-block;
  width: 100px;
  height: 30px;
  line-height: 30px;
  background: #409EFF;
  position: relative;
  text-align: center;
  color: #FFFFFF;
  border: 1px solid #DCDFE6;
}

/*.upload-file {*/
/*  position: absolute;*/
/*  top: 0;*/
/*  left: 0;*/
/*  width: 100%;*/
/*  height: 100%;*/
/*  !*透明度为0*!*/
/*  opacity: 0%;*/
/*  cursor: pointer;*/
/*}*/


</style>