import { createRouter, createWebHashHistory } from "vue-router";
import Home from "../views/Home.vue";

const routes = [
  {
    path: "/",
    redirect: "/dashboard",
  },
  {
    path: "/",
    name: "Home",
    component: Home,
    children: [
      {
        path: "/dashboard",
        name: "dashboard",
        meta: {
          title: "系统首页",
        },
        component: () =>
          import(/* webpackChunkName: "dashboard" */ "../views/Dashboard.vue"),
      },
      {
        path: "/upload",
        name: "upload",
        meta: {
          title: "上传实检名单",
        },
        component: () =>
          import(/* webpackChunkName: "upload" */ "../views/Upload.vue"),
      },
      {
        path: "/shouldinspect",
        name: "shouldinspect",
        meta: {
          title: "应检数据上传",
        },
        component: () =>
          import(/* webpackChunkName: "table" */ "../views/ShouldInspect.vue"),
      },
      {
        path: "/noinspect",
        name: "noinspect",
        meta: {
          title: "日检未检",
        },
        component: () =>
          import(/* webpackChunkName: "table" */ "../views/NoInspect.vue"),
      },
      {
        path: "/inspected",
        name: "inspected",
        meta: {
          title: "日检实检查看",
        },
        component: () =>
          import(/* webpackChunkName: "table" */ "../views/Inspected.vue"),
      },
      {
        path: "/search14",
        name: "search14",
        meta: {
          title: "单人查询",
        },
        component: () =>
          import(/* webpackChunkName: "table" */ "../views/Search14.vue"),
      },
      {
        path: "/historyDataDownload",
        name: "historyDataDownload",
        meta: {
          title: "历史数据下载",
        },
        component: () =>
            import(/* webpackChunkName: "table" */ "../views/HistoryDataDownload.vue"),
      },
      {
        path: "/stageShouldCheckUpload",
        name: "stageShouldCheckUpload",
        meta: {
          title: "阶段应检上传",
        },
        component: () =>
          import(/* webpackChunkName: "table" */ "../views/stageShouldCheckUpload.vue"),
      },
      {
        path: "/StageShouldCheckNoCheck",
        name: "stageShouldCheckNoCheck",
        meta: {
          title: "阶段检测情况",
        },
        component: () =>
          import(/* webpackChunkName: "table" */ "../views/StageShouldCheckNoCheck.vue"),
      },
      {
        path: "/batchSearch",
        name: "batchSearch",
        meta: {
          title: "批量查询",
        },
        component: () =>
            import(/* webpackChunkName: "table" */ "../views/batchSearch.vue"),
      },

      {
        path: "/user",
        name: "user",
        meta: {
          title: "个人中心",
        },
        component: () =>
          import(/* webpackChunkName: "user" */ "../views/User.vue"),
      },
      {
        path: "/permission",
        name: "permission",
        meta: {
          title: "权限管理",
          permission: true,
        },
        component: () =>
          import(
            /* webpackChunkName: "permission" */ "../views/Permission.vue"
          ),
      },
      {
        path: "/i18n",
        name: "i18n",
        meta: {
          title: "国际化语言",
        },
        component: () =>
          import(/* webpackChunkName: "i18n" */ "../views/I18n.vue"),
      },

      {
        path: "/404",
        name: "404",
        meta: {
          title: "找不到页面",
        },
        component: () =>
          import(/* webpackChunkName: "404" */ "../views/404.vue"),
      },
      {
        path: "/403",
        name: "403",
        meta: {
          title: "没有权限",
        },
        component: () =>
          import(/* webpackChunkName: "403" */ "../views/403.vue"),
      }




    ],
  },
  {
    path: "/login",
    name: "login",
    meta: {
      title: "登录",
    },
    component: () =>
      import(/* webpackChunkName: "login" */ "../views/Login.vue"),
  },
];

const router = createRouter({
  history: createWebHashHistory(),
  routes,
});

// 加权限用

// router.beforeEach((to, from, next) => {
//   document.title = `${to.meta.title} | vue-manage-system`;
//   const role = localStorage.getItem("username");
//   if (!role && to.path !== "/login") {
//     next("/login");
//   } else if (to.meta.permission) {
//     // 如果是管理员权限则可进入，这里只是简单的模拟管理员权限而已
//     role === "admin" ? next() : next("/403");
//   } else {
//     next();
//   }
// });

export default router;
