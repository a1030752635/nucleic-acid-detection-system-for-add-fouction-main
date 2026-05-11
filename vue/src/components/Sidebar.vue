<template>
  <div class="sidebar">
    <!--    :default-active="onRoutes"-->
    <!--    :collapse="collapse"-->
<!--    <el-menu-->
<!--        class="sidebar-el-menu"-->
<!--        background-color="#324157"-->
<!--        text-color="#bfcbd9"-->
<!--        active-text-color="#20a0ff"-->
<!--        unique-opened-->
<!--        router-->
<!--    >-->
<!--      <template v-for="(item) in items">-->
<!--        <template v-if="item.subs!=null">-->
<!--          <el-submenu :index="item.index" :key="item.index">-->
<!--            <template #title>-->
<!--              <i :class="item.icon"></i>-->
<!--              <span>{{ item.title }}</span>-->
<!--            </template>-->
<!--            <template v-for="subItem in item.subs">-->
<!--              <el-submenu-->
<!--                  v-if="subItem.subs"-->
<!--                  :index="subItem.index"-->
<!--                  :key="subItem.index"-->
<!--              >-->
<!--                <template #title>{{ subItem.title }}</template>-->
<!--                <el-menu-item-->
<!--                    v-for="(threeItem, i) in subItem.subs"-->
<!--                    :key="i"-->
<!--                    :index="threeItem.index"-->
<!--                >-->
<!--                  {{ threeItem.title }}-->
<!--                </el-menu-item>-->
<!--              </el-submenu>-->
<!--              <el-menu-item v-else :index="subItem.index" :key="subItem.index"-->
<!--              >{{ subItem.title }}-->
<!--              </el-menu-item>-->
<!--            </template>-->
<!--          </el-submenu>-->
<!--        </template>-->
<!--        <template v-else>-->
<!--          <el-menu-item :index="item.index" :key="item.index">-->
<!--            <i :class="item.icon"></i>-->
<!--            <template #title>{{ item.title }}</template>-->
<!--          </el-menu-item>-->
<!--        </template>-->
<!--      </template>-->
<!--    </el-menu>-->

    <el-menu class="sidebar-el-menu" :default-active="onRoutes" :collapse="collapse" background-color="#324157"
             text-color="#bfcbd9" active-text-color="#20a0ff" unique-opened router>
      <template v-for="item in items">
        <template v-if="item.subs">
          <el-submenu :index="item.index" :key="item.index">
            <template #title>
              <i :class="item.icon"></i>
              <span>{{ item.title }}</span>
            </template>
            <template v-for="subItem in item.subs">
              <el-submenu v-if="subItem.subs" :index="subItem.index" :key="subItem.index">
                <template #title>{{ subItem.title }}</template>
                <el-menu-item v-for="(threeItem, i) in subItem.subs" :key="i" :index="threeItem.index">
                  {{ threeItem.title }}</el-menu-item>
              </el-submenu>
              <el-menu-item v-else :index="subItem.index" :key="subItem.index">{{ subItem.title }}
              </el-menu-item>
            </template>
          </el-submenu>
        </template>
        <template v-else>
          <el-menu-item :index="item.index" :key="item.index">
            <i :class="item.icon"></i>
            <template #title>{{ item.title }}</template>
          </el-menu-item>
        </template>
      </template>
    </el-menu>
  </div>
</template>

<script>
import {computed, reactive, watch} from "vue";
import {useStore} from "vuex";
import {useRoute} from "vue-router";

export default {
  setup() {
    const items = reactive([
      {
        icon: "el-icon-lx-home",
        index: "/dashboard",
        title: "系统首页",
      },
      {
        icon: "el-icon-lx-calendar",
        index: "3",
        title: "日检比对",
        subs: [
          {
            index: "/shouldinspect",
            title: "应检数据上传",
          },
          {
            index: "/inspected",
            title: "日检实检查看",
          },
          {
            index: "/noinspect",
            title: "日检未检",
          },
        ],
      },
      {
        icon: "el-icon-data-analysis",
        index: "4",
        title: "阶段比对",
        subs: [
          {
            index: "/stageShouldCheckUpload",
            title: "阶段应检上传",
          },
          {
            index: "/StageShouldCheckNoCheck",
            title: "阶段检测情况",
          }
        ]
      },
      {
        icon: "el-icon-search",
        index: "5",
        title: "历史查询",
        subs: [
          {
            index: "/search14",
            title: "单人查询",
          },
          {
            index: "/batchSearch",
            title: "批量查询",
          }, {
            index: "/historyDataDownload",
            title: "历史数据下载",
          }
        ]
      },
      {
        icon: "el-icon-upload2",
        index: "/upload",
        title: "上传实检名单",
      },

    ]);

    const route = useRoute();

    const onRoutes = computed(() => {
      return route.path;
    });

    const store = useStore();
    const collapse = computed(() => store.state.collapse);

    return {
      items,
      onRoutes,
      collapse,
    };
  },
};
</script>

<style scoped>
.sidebar {
  display: block;
  position: absolute;
  left: 0;
  top: 70px;
  bottom: 0;
  overflow-y: scroll;
}

.sidebar::-webkit-scrollbar {
  width: 0;
}

.sidebar-el-menu:not(.el-menu--collapse) {
  width: 250px;
}

.sidebar > ul {
  height: 100%;
}
</style>
