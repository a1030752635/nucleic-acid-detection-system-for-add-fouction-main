<template>
  <div>
    <el-row :gutter="20">
      <el-col :span="24">
        <!--          校医院上传组件-->
        <el-card shadow="hover" style="text-align: center;display:block;">
          <div class="content-title">校医院实检名单上传</div>
          <el-upload
              class="upload-demo"
              drag
              :headers="headers"
              accept=".xls,.xlsx"
              :on-success="uploadSuccessFun"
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


        </el-card>
      </el-col>

      <el-col :span="12">
      </el-col>
    </el-row>
  </div>
</template>

<script>
import {ref, reactive, onMounted, computed, onBeforeMount} from "vue";
import {getIsAllowUpload} from "../api/upload";
import {useStore, mapState} from "vuex";

import storage from "../utils/storage.js";
import router from "../router";
import {ElMessage} from "element-plus";
import {useRoute} from "vue-router";


export default {
  name: "upload",

  setup() {
    // 如果没有登陆就跳转登录页面
    function goLogin() {
      const username = localStorage.getItem("username");
      if (!username) {
        router.push({name: "login"});
      }
    }
    // 获取标签，路由
    const tagsList = computed(() => store.state.tagsList);
    const route = useRoute();
    // 判断上传权限
    function inspectUploadPerms(){
      const department = localStorage.getItem("department");
      if(department!=="超级管理员"&&department!=="校医院"){
        router.push({name: "403"})
      }
    }

    onMounted(() => {
      goLogin();
      inspectUploadPerms();
    });
    const store = useStore();
    const inspectedTableDataToday = ref([]);
    // let isShowInspectedTable = ref()
    const submit = () => {
    };


    // 是否允许上传
    // let isAllowUpload = reactive()
    // function changeisShow(){
    //   isAllowUpload = !isAllowUpload
    //   console.log(isAllowUpload)
    // }
    // vuex 数据一刷新就没了，我存到sessionStorage里面
    // let isShowInspectedTable = uploadData.state.isShowInspectedTable
    let isShowInspectedTable = storage.getSessionObject("isShowInspectedTable");

    // 上传文件带上请求头
    const headers = {
      department: "Bearer " + (encodeURIComponent(localStorage.department) || ""),
    }

    function deleteUploadFile(file) {
      // console.log(file.name)
      // 点击了取消文件
      console.log("点击了取消上传")
    }

    function uploadSuccessFun(res, file, fileList) {
      console.log(res);
      if (res.code === 202) {
        ElMessage.warning("权限不足，已拒绝本次上传");
      } else {
        ElMessage.success("上传成功，数据已提交")
      }
      router.push({name: "inspected"});
    }

    return {
      uploadSuccessFun,
      inspectedTableDataToday,
      isShowInspectedTable,
      submit,
      deleteUploadFile,
      headers,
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