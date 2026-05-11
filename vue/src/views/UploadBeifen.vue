<template>
  <div>
    <el-row :gutter="20">
      <el-col :span="12" >
        <!--          校医院上传组件-->
        <el-card shadow="hover">
          <div class="content-title" v-show="isAllowUpload" >校医院实检名单上传</div>
          <el-upload
              class="upload-demo"
              drag
              accept=".xls,.xlsx"
              :before-remove="deleteUploadFile"
              action="/api/uploadRealCheckToday"
          >
            <!--            ref="uploadHospitalRef"-->
            <!-- auto-upload="false" -->
            <!-- :on-change="onChange" -->
            <!--            :disabled="isAllowUpload"-->
            <!--            :before-upload = "getIsAllowUploadFun"-->
            <i class="el-icon-upload"></i>
            <div class="el-upload__text">
              将文件拖到此处，或<em>点击上传</em>
            </div>
            <div class="el-upload__tip"></div>
          </el-upload>
          <!-- <el-button class="ml-3" type="success" @click="submitUpload">
            上传到服务器
          </el-button> -->
          <!-- <input
            type="file"
            accept=".xls,.xlsx"
            class="upload-file"
            @change="changeExcel($event)"
          /> -->
          <!-- <el-button type="primary">发送</el-button> -->
          <!--         实检表格    v-if="isShowInspectedTable"-->
          <!--          <el-table-->
          <!--            :data="inspectedTableDataToday"-->
          <!--            :default-sort="{ prop: 'date', order: 'descending' }"-->
          <!--            style="width: 100%; margin-top: 20px"-->
          <!--          >-->
          <!--            <el-table-column prop="name" label="姓名" />-->
          <!--            <el-table-column prop="idnumber" label="身份证号" />-->
          <!--            <el-table-column prop="college" label="学院" />-->
          <!--            <el-table-column prop="date" label="检测日期" />-->
          <!--          </el-table>-->
          <div v-show="isAllowUpload" >校医院实检名单上传</div>
          <input type="button" @click='changeisShow' value="切换">

        </el-card>
      </el-col>

      <el-col :span="12">
        <!--        <el-card shadow="hover">-->
        <!--          <div class="content-title">各学院应检名单上传</div>-->
        <!--          &lt;!&ndash; <el-upload-->
        <!--            class="upload-demo"-->
        <!--            drag-->
        <!--            action="https://jsonplaceholder.typicode.com/posts/"-->
        <!--            multiple-->
        <!--          >-->
        <!--            <i class="el-icon-upload"></i>-->
        <!--            <div class="el-upload__text">-->
        <!--              将文件拖到此处，或<em>点击上传</em>-->
        <!--            </div>-->
        <!--            <div class="el-upload__tip" slot="tip"></div>-->
        <!--          </el-upload> &ndash;&gt;-->

        <!--          <el-upload-->
        <!--            class="upload-demo"-->
        <!--            drag-->
        <!--            action="/api/shouldCheck/uploadShouldCheckTable"-->
        <!--            multiple-->
        <!--          >-->
        <!--            &lt;!&ndash; <el-icon><UploadFilled /></el-icon> &ndash;&gt;-->
        <!--            <i class="el-icon-upload"></i>-->
        <!--            &lt;!&ndash; <el-icon class="el-icon&#45;&#45;upload"><UploadFilled /></el-icon> &ndash;&gt;-->
        <!--            <div class="el-upload__text">-->
        <!--              将文件拖到此处，或<em>点击上传</em>-->
        <!--            </div>-->
        <!--          </el-upload>-->
        <!--        </el-card>-->
      </el-col>
    </el-row>
  </div>
</template>

<script>
import {ref, reactive, onMounted, computed, onBeforeMount} from "vue";
import {getIsAllowUpload} from "../api/upload";
import {useStore, mapState} from "vuex";

import storage from "../utils/storage.js";


export default {
  name: "upload",

  setup() {
    const store = useStore();
    const inspectedTableDataToday = ref([]);
    // let isShowInspectedTable = ref()
    const submit = () => {
    };
    // const uploadHospitalRef = ref();
    // const submitUploadHospitalRef = () => {
    //   uploadHospitalRef.value.submit();
    // };

    // 是否允许上传
    let isAllowUpload = ref()

    // vuex 数据一刷新就没了，我存到sessionStorage里面
    // let isShowInspectedTable = uploadData.state.isShowInspectedTable
    let isShowInspectedTable = storage.getSessionObject("isShowInspectedTable");


    function getIsAllowUploadFun() {
      isAllowUpload = true
      // console.log(isAllowUpload)
      // getIsAllowUpload().then((res)=>{
      //   isAllowUpload = true
      // })
    }

    function changeisShow(){
      isAllowUpload = !isAllowUpload
      console.log(isAllowUpload)
    }

    // onBeforeMount(()=>{
    //   getIsAllowUploadFun()
    // })

    onMounted(() => {
      getIsAllowUploadFun()
    });


    function deleteUploadFile(file) {
      // console.log(file.name)
      // 点击了取消文件
      console.log("点击了取消上传")
    }


    return {
      // getDataInspectedTableDataToday,
      inspectedTableDataToday,
      isShowInspectedTable,
      // changeExcel,
      // submitUploadHospitalRef,
      submit,
      // onChange,
      isAllowUpload,
      deleteUploadFile,
      changeisShow,
    };
  },
};
</script>

<style scoped>
.content-title {
  font-weight: 400;
  line-height: 50px;
  margin: 10px 0;
  font-size: 22px;
  color: #1f2f3d;
}
</style>