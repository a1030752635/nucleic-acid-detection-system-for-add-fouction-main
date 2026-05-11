import axios from 'axios';

const service = axios.create({
    // process.env.NODE_ENV === 'development' 来判断是否开发环境
    // easy-mock服务挂了，暂时不使用了
    // baseURL: 'https://www.easy-mock.com/mock/592501a391470c0ac1fab128',
    // 超时
    timeout: 5000,
    // axios中请求配置有baseURL选项，表示请求URL公共部分
    // 在api/download/response.js里面还有一份封装，改的时候要同时改过来
    baseURL: "http://localhost:3000"+'/api',
    // baseURL: "http://82.156.239.121:3000"+'/api',
    // 设置Content-Type，规定了前后端的交互使用json
    headers: { "Content-Type": "application/json;charset=utf-8" },
});

service.interceptors.request.use(
    config => {
        const username = localStorage.getItem('username')
        if (username) {
            // 请求头携带token
            config.headers.username = username
        }
        const department = localStorage.getItem('department')
        if (department) {
            // 请求头携带departrmenrt
            config.headers.department = encodeURIComponent(department)
        }
        return config;
    },
    error => {
        console.log(error);
        return Promise.reject();
    }
);

service.interceptors.response.use(
    response => {
        if (response.status === 200) {
            return response.data;
        } else {
            Promise.reject();
        }
    },
    error => {
        console.log(error);
        return Promise.reject();
    }
);

export default service;
