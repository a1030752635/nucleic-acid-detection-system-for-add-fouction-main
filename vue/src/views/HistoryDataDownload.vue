<template>

  <div class="container">
    <el-row :gutter="20">
      <el-col :span="2"></el-col>
      <el-col :span="18" style="text-align: center;display:block;">
        <div class="demo-date-picker">
          <div class="block">
            <span class="demonstration">选择日期: </span>
            <el-date-picker
                v-model="searchHistoryForm.selectStageDate"
                type="daterange"
                unlink-panels
                value-format="YYYY-MM-DD"
                range-separator="到"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
            />
          </div>
        </div>
      </el-col>
      <el-col :span="4">
        <el-button
            id="downloadBtn"
            style="float: right"
            type="primary"
            icon="el-icon-download"
            @click="downloadReportFun"
        >下载选定日期历史数据
        </el-button>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="mt30">
      <el-col :span="24">
        <!--        柱状图-->
        <el-card shadow="hover" class="mt30">
          <schart
              class="charH"
              ref="bar"
              canvasId="bar"
              :options="barChartData"
          ></schart>
        </el-card>


      </el-col>
<!--      <el-col :span="12">-->
<!--        &lt;!&ndash;        折线图&ndash;&gt;-->
<!--        <el-card shadow="hover" class="mt30">-->
<!--          <schart-->
<!--              class="charH"-->
<!--              ref="line"-->
<!--              canvasId="line"-->
<!--              :options="lineChartData"-->
<!--          ></schart>-->
<!--        </el-card>-->
<!--      </el-col>-->
    </el-row>
    <el-row :gutter="20">

      <el-col :span="24">
        <el-tooltip class="item" effect="light" content="[快速下载]可以帮您迅速定位到想要下载的时间，只需点击右侧的[下载]按钮即可完成下载。" placement="top-start">
          <el-button
              type="text">
            快速下载<i class="el-icon-view el-icon--right"></i>
          </el-button>
        </el-tooltip>

        <el-table
            :data="nearDate"
            border
            stripe
            highlight-current-row
            ref="multipleTable">
          <el-table-column
              prop="value"
              label="日期"
              align="center"
          >
          </el-table-column>

          <el-table-column label="操作" align="center">
            <template #default="scope">
              <el-button
                  type="text"
                  icon="el-icon-download"
                  @click="downloadReportByDayFun(scope.$index, scope.row)"
              >下载
              </el-button>
            </template>
          </el-table-column>

        </el-table>
      </el-col>
    </el-row>



  </div>
</template>

<script>

import {ElMessage} from "element-plus";
import {onMounted, reactive} from "vue";
import {downloadHistoryStageReport} from "../api/download";
import Schart from "vue-schart";
import {getWeekStatistics} from "../api/historyDataDownload";
import router from "../router";

export default {
  name: "HistoryDataDownload",
  components: {Schart},
  setup() {
    // 如果没有登陆就跳转登录页面
    function goLogin() {
      const username = localStorage.getItem("username");
      if (!username) {
        router.push({name: "login"});
      }
    }
    onMounted(()=>{
      goLogin();
    })

    // 搜索条件
    const searchHistoryForm = reactive({
      selectStageDate: "",
    });

    const downloadReportByDayFun = (index, row) => {
      const dateTemp = [row.value, row.value];
      searchHistoryForm.selectStageDate = dateTemp;
      downloadReportFun(dateTemp);
    };

    const downloadReportFun = () => {
      if (searchHistoryForm.selectStageDate === "") {
        ElMessage.warning("请选择搜索时间");
      } else {
        console.log(searchHistoryForm.selectStageDate);
        downloadHistoryStageReport(searchHistoryForm).then((res) => {
          ElMessage.success("已创建下载任务");
        })
      }
    }

    const nearDate = reactive([]);
    const getAgo = (startDate, valueTime) => {
      const date = new Date(startDate);
      const newDate = new Date(date.getFullYear(), date.getMonth(), date.getDate() + valueTime);
      const Y = newDate.getFullYear();
      let M = newDate.getMonth() + 1;
      let D = newDate.getDate();
      M = M < 10 ? "0" + M : M;
      D = D < 10 ? '0' + D : D;
      const input = reactive({
        value: Y + "-" + M + "-" + D
      })
      nearDate.push(input);
    }
    const getNear = () => {
      for (let i = -1; i >= -7; i--) {
        let date = new Date();
        getAgo(date, i);
      }
      console.log(nearDate);
    }
    const init = () => {
      getNear();
      getLineData();
    }

    // // 折线图默认值
    // const lineChartData = reactive({
    //     type: "line",
    //     title: {
    //       text: "最近一周核酸检测数据趋势图",
    //     },
    //     labels: ["周一", "周二", "周三", "周四", "周五", "周六", "周天"],
    //     datasets: [
    //       {
    //         label: "应检",
    //         data: [234, 278, 270, 190, 230, 212, 340],
    //       },
    //       {
    //         label: "实检",
    //         data: [164, 178, 190, 135, 160, 200, 320],
    //       },
    //       {
    //         label: "应检未检",
    //         data: [4, 8, 15, 5, 12, 2, 3],
    //       },
    //     ],
    // })
    // 柱状图默认值
    const barChartData = reactive({
        type: "bar",
        title: {
          text: "最近一周核酸检测实际数量图",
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
    })


    const getLineData = () => {
      getWeekStatistics().then(
          (res) => {
            // // 折线图
            // lineChartData.labels = res.data.labels;
            // lineChartData.datasets[0].data = res.data.datasets[0];
            // lineChartData.datasets[1].data = res.data.datasets[1];
            // lineChartData.datasets[2].data = res.data.datasets[2];

            // 柱状图
            barChartData.labels = res.data.labels;
            barChartData.datasets[0].data = res.data.datasets[0];
            barChartData.datasets[1].data = res.data.datasets[1];
            barChartData.datasets[2].data = res.data.datasets[2];
            console.log(res);
          }
      )
    };
    init();


    return {
      // lineChartData,
      barChartData,
      nearDate,
      searchHistoryForm,
      downloadReportFun,
      downloadReportByDayFun,
    };
  },
};
</script>

<style scoped>
.charH {
  height: 300px;
}

.mt30 {
  margin-top: 30px;
}
</style>