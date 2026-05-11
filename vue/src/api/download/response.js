import axios from 'axios';

const service = axios.create({
    // 超时
    timeout: 5000,
    // axios中请求配置有baseURL选项，表示请求URL公共部分
    // baseURL: "http://82.156.239.121:3000"+'/api',
    baseURL: "http://localhost:3000"+'/api',
    // 设置Content-Type，规定了前后端的交互使用json
    headers: { "Content-Type": "application/json;charset=utf-8" },
});

service.interceptors.request.use(
    config => {
        const username = localStorage.getItem('username')
        if (username) {
            // 请求头携带username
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
            return response;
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