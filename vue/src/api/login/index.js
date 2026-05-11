import request from "../../utils/request";

// // 用户登陆
// export function login(data) {
//     return request({
//         url: "/user/login",
//         method: "post",
//         data: data,
//     });
// }

// 用户登陆
export function LOGIN(data) {
    return request({
        url: "/user/login",
        method: "post",
        data: data,
    });
}

// 超级管理员重置密码
export function resetpassword(data) {
    return request({
        url: "/user/resetpassword",
        method: "post",
        data: data,
    });
}




