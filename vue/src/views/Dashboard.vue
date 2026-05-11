<template>
  <div>
    <el-row :gutter="20">
      <el-col :span="24">
        <el-card shadow="hover" class="textcard-center">
          <h1>青岛科技大学核酸检测统计平台</h1>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="mgb20">
      <el-col :span="8">
        <el-card shadow="hover" :body-style="{ padding: '0px' }">
          <div class="grid-content grid-con-1">
            <i class="el-icon-user grid-con-icon"></i>
            <div class="grid-cont-right">
              <div class="grid-num">{{ threeValueNew.shouldInspectCount }}</div>
              <div style="font-size: 16px">{{ threeValueNew.shouldInspectTime }}<span>应检测人数</span></div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover" :body-style="{ padding: '0px' }">
          <div class="grid-content grid-con-2">
            <i class="el-icon-message-solid grid-con-icon"></i>
            <div class="grid-cont-right">
              <div class="grid-num">{{ threeValueNew.inspectedCount }}</div>
              <div style="font-size: 16px">{{ threeValueNew.inspectedTime }}<span>实检测人数</span></div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover" :body-style="{ padding: '0px' }">
          <div class="grid-content grid-con-3">
            <i class="el-icon-message grid-con-icon"></i>
            <div class="grid-cont-right">
              <div class="grid-num">{{ threeValueNew.noInspectCount }}</div>
              <div style="font-size: 16px">{{ threeValueNew.noInspectTime }}<span>应检未检人数</span></div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!--    图表-->
    <el-row :gutter="20">
<!--      <el-col :span="0">-->
<!--        &lt;!&ndash;        折线图&ndash;&gt;-->
<!--        <el-card shadow="hover">-->
<!--          <schart-->
<!--              ref="line"-->
<!--              class="schart"-->
<!--              canvasId="line"-->
<!--              :options="options2"-->
<!--          ></schart>-->
<!--        </el-card>-->
<!--        &lt;!&ndash;        柱状图&ndash;&gt;-->
<!--        <el-card shadow="hover">-->
<!--          <schart-->
<!--              ref="bar"-->
<!--              class="schart"-->
<!--              canvasId="bar"-->
<!--              :options="options"-->
<!--          ></schart>-->
<!--        </el-card>-->
<!--      </el-col>-->

      <el-col :span="24">
        <!--展示学院是否上传的表格-->
        <el-card shadow="hover">
          <div style="text-align: center;margin-bottom: 5px">
            <h3>各单位应检表上传情况</h3>
          </div>

          <el-table
              ref="tableRef"
              :border="true"
              row-key="date"
              :data="showCollegeSubmitted"
              style="width: 100%"
              stripe
          >
            <el-table-column
                prop="atime"
                label="应检表上传时间"
                sortable
                width="180"
                column-key="date"
                align="center"
            />
            <el-table-column prop="department" label="单位" align="center"/>
            <el-table-column label="人员类别" align="center">
              <el-table-column
                  prop="undergraduate"
                  label="本专科生"
                  align="center"
                  :filters="[
                { text: '已上传', value: '1' },
                { text: '未上传', value: '0' },
              ]"
                  :filter-method="filterTagUndergraduate"
                  filter-placement="bottom-end"
              >
                <template #default="scope">
                  <el-tag
                      :type="scope.row.undergraduate === '0' ? '' : 'success'"
                      disable-transitions
                  >{{ scope.row.undergraduate === '1' ? "已上传" : "未上传" }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column
                  prop="postgraduate"
                  label="研究生"
                  align="center"
                  :filters="[
                { text: '已上传', value: '1' },
                { text: '未上传', value: '0' },
              ]"
                  :filter-method="filterTagPostgraduate"
                  filter-placement="bottom-end"
              >
                <template #default="scope">
                  <el-tag
                      :type="scope.row.postgraduate === '0' ? '' : 'success'"
                      disable-transitions
                  >{{ scope.row.postgraduate === '1' ? "已上传" : "未上传" }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column
                  prop="faculty"
                  label="教职工"
                  align="center"
                  :filters="[
                { text: '已上传', value: '1' },
                { text: '未上传', value: '0' },
              ]"
                  :filter-method="filterTagFaculty"
                  filter-placement="bottom-end"
              >
                <template #default="scope">
                  <el-tag
                      :type="scope.row.faculty === '0' ? '' : 'success'"
                      disable-transitions
                  >{{ scope.row.faculty === '1' ? "已上传" : "未上传" }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column
                  prop="tag"
                  label="高暴露"
                  align="center"
                  :filters="[
                { text: '已上传', value: '1' },
                { text: '未上传', value: '0' },
              ]"
                  :filter-method="filterTagHighExposure"
                  filter-placement="bottom-end"
              >
                <template #default="scope">
                  <el-tag
                      :type="scope.row.highExposure === '0' ? '' : 'success'"
                      disable-transitions
                  >{{ scope.row.highExposure === '1' ? "已上传" : "未上传" }}
                  </el-tag>
                </template>
              </el-table-column>
            </el-table-column>

          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import Schart from "vue-schart";
import {ref, reactive} from "vue";
import {onMounted} from "vue";
import router from "../router";
import {useStore} from "vuex";
import {getThreeValue, getCollegeSubmittedData} from "../api/dashboard";
import {ElMessage} from "element-plus";

export default {
  name: "dashboard",
  components: {Schart},
  setup() {
    const store = useStore();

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

    // 分栏三值
    const threeValueNew = reactive({
      noInspectCount: "",
      shouldInspectCount: "",
      inspectedCount: "",
      shouldInspectTime:"",
      inspectedTime:"",
      noInspectTime:"",
    });
    let threeValue = reactive([0, 0, 0]);

    const showCollegeSubmitted = ref([]);
    const dashboardInit = async () => {
      // 这个是使用vuex，修改变量的请求写法
      // store.dispatch("getCollegeSubmitted", collegeSubmitted)
      //     .then((res) => {
      //       console.log(res);
      //       collegeSubmitted.value = res.list;
      //       // pageTotal.value = res.pageTotal || 50;
      //     })
      //

      // 显示学院已提交
      getCollegeSubmittedData().then((res) => {
        if(res.data===null){
          // ElMessage.warning("没有查找到数据");
        }else{
          // 定义一个对象数组接收一下
          let CollegeSubmittedDataObject = res.data;
          for (let i = 0; i < res.data.length; i++) {
            CollegeSubmittedDataObject[i].postgraduate = '0'
            CollegeSubmittedDataObject[i].undergraduate = '0'
            CollegeSubmittedDataObject[i].faculty = '0'
            CollegeSubmittedDataObject[i].highExposure = '0'
            // 赋值
            if (CollegeSubmittedDataObject[i].identity === "研究生") {
              CollegeSubmittedDataObject[i].postgraduate = '1'
            } else if (CollegeSubmittedDataObject[i].identity === "本专科生") {
              CollegeSubmittedDataObject[i].undergraduate = '1'
            } else if (CollegeSubmittedDataObject[i].identity === "教职工") {
              CollegeSubmittedDataObject[i].faculty = '1'
            } else if (CollegeSubmittedDataObject[i].identity === "高暴露") {
              CollegeSubmittedDataObject[i].highExposure = '1'
            }
            // 去重
            for (let j = 0; j < i; j++) {
              if (CollegeSubmittedDataObject[j].department === CollegeSubmittedDataObject[i].department) {

                if (CollegeSubmittedDataObject[i].identity === "研究生") {
                  CollegeSubmittedDataObject[j].postgraduate = '1'
                }
                if (CollegeSubmittedDataObject[i].identity === "本专科生") {
                  CollegeSubmittedDataObject[j].undergraduate = '1'
                }
                if (CollegeSubmittedDataObject[i].identity === "教职工") {
                  CollegeSubmittedDataObject[j].faculty = '1'
                }
                if (CollegeSubmittedDataObject[i].identity === "高暴露") {
                  CollegeSubmittedDataObject[j].highExposure = '1'
                }
                delete CollegeSubmittedDataObject[i]
                CollegeSubmittedDataObject.splice(i, 1)
                i--
              }
            }
          }
          showCollegeSubmitted.value = CollegeSubmittedDataObject;
        }


      });

      // 请求分栏3值
      getThreeValue().then((res) => {
        threeValue = res.data;
        threeValueNew.shouldInspectCount = threeValue[0].statusNum
        threeValueNew.shouldInspectTime = threeValue[0].atime
        threeValueNew.inspectedCount = threeValue[1].statusNum
        threeValueNew.inspectedTime = threeValue[1].atime
        threeValueNew.noInspectCount = threeValue[2].statusNum
        threeValueNew.noInspectTime = threeValue[2].atime
      });
    };

    dashboardInit();


    const options = {
      type: "bar",
      title: {
        text: "最近一周应检未检统计图",
      },
      xRorate: 25,
      labels: ["周一", "周二", "周三", "周四", "周五", "周六", "周天"],
      datasets: [
        {
          label: "应检",
          data: [234, 278, 270, 190, 230, 212, 340],
        },
        {
          label: "实检",
          data: [164, 178, 190, 135, 160, 200, 320],
        },
        {
          label: "应检未检",
          data: [4, 8, 15, 5, 12, 2, 3],
        },
      ],
    };
    const options2 = {
      type: "line",
      title: {
        text: "最近一周应检未检趋势图",
      },
      labels: ["周一", "周二", "周三", "周四", "周五", "周六", "周天"],
      datasets: [
        {
          label: "应检",
          data: [234, 278, 270, 190, 230, 212, 340],
        },
        {
          label: "实检",
          data: [164, 178, 190, 135, 160, 200, 320],
        },
        {
          label: "应检未检",
          data: [4, 8, 15, 5, 12, 2, 3],
        },
      ],
    };

    // 表格筛选函数
    const filterTagUndergraduate = (value, row) => {
      return row.undergraduate === value;
    };
    const filterTagPostgraduate = (value, row) => {
      return row.postgraduate === value;
    };
    const filterTagFaculty = (value, row) => {
      return row.faculty === value;
    };
    const filterTagHighExposure = (value, row) => {
      return row.highExposure === value;
    };

    return {
      // name,
      threeValue,
      threeValueNew,
      options,
      options2,
      showCollegeSubmitted,
      filterTagUndergraduate,
      filterTagPostgraduate,
      filterTagFaculty,
      filterTagHighExposure
    };
  },
};
</script>

<style scoped>
.el-row {
  margin-bottom: 20px;
}

.grid-content {
  display: flex;
  align-items: center;
  height: 100px;
}

.grid-cont-right {
  flex: 1;
  text-align: center;
  font-size: 14px;
  color: #999;
}

.grid-num {
  font-size: 30px;
  font-weight: bold;
}

.grid-con-icon {
  font-size: 50px;
  width: 100px;
  height: 100px;
  text-align: center;
  line-height: 100px;
  color: #fff;
}

.grid-con-0 .grid-con-icon {
  background: rgb(242, 94, 67);
}

.grid-con-0 .grid-num {
  color: rgb(242, 94, 67);
}

.grid-con-1 .grid-con-icon {
  background: rgb(45, 140, 240);
}

.grid-con-1 .grid-num {
  color: rgb(45, 140, 240);
}

.grid-con-2 .grid-con-icon {
  background: rgb(100, 213, 114);
}

.grid-con-2 .grid-num {
  color: rgb(45, 140, 240);
}

.grid-con-3 .grid-con-icon {
  background: rgb(245, 166, 35);
}

.grid-con-3 .grid-num {
  color: rgb(45, 140, 240);
}

.user-info {
  display: flex;
  align-items: center;
  padding-bottom: 20px;
  border-bottom: 2px solid #ccc;
  margin-bottom: 20px;
}

.user-info-cont div:first-child {
  font-size: 30px;
  color: #222;
}


.user-info-list span {
  margin-left: 70px;
}

.mgb20 {
  margin-bottom: 20px;
}

.schart {
  width: 100%;
  height: 300px;
}

.textcard-center {
  text-align: center;
}
</style>
