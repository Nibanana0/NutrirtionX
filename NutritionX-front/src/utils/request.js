//定制请求的实例

//导入axios  npm install axios
import axios from 'axios';
import { ElMessage } from 'element-plus'
//定义一个变量,记录公共的前缀  ,  baseURL
const baseURL = '/api';
const instance = axios.create({baseURL})
import { useTokenStore } from "@/stores/token.js";
import router from '@/router';
//添加请求拦截器
instance.interceptors.request.use(
    (config)=>{
        //请求前的回调
        //添加token - 直接从localStorage获取，因为拦截器在Vue实例外运行
        const token = localStorage.getItem('token')
        
        if(token && token.trim() !== ''){
            // 确保token格式正确，添加Bearer前缀
            config.headers.Authorization = `Bearer ${token}`
            console.log('请求拦截器：设置Authorization头:', config.headers.Authorization)
        } else {
            console.log('请求拦截器：未找到有效token')
        }
        return config

    },
    (err)=>{
        //请求错误的回调
        Promise.reject(err)
    }
    
)
//添加响应拦截器
instance.interceptors.response.use(
    result=>{
        // 如果是流式响应（text/event-stream）或文本类型，直接返回原始数据
        const contentType = result.headers['content-type'] || '';
        if (contentType.includes('text/event-stream') || 
            contentType.includes('text/html') || 
            contentType.includes('text/plain')) {
            return result.data;
        }

        // 期望服务端返回统一结构 { code, message, data }
        const data = result.data;
        if (data && typeof data === 'object' && Object.prototype.hasOwnProperty.call(data, 'code')) {
            if (data.code === 0) {
                return data;
            }
            ElMessage.error(data.message ? data.message : '服务异常');
            return Promise.reject(data);
        }

        // 非统一结构，直接返回原始数据（兼容特殊接口）
        return data;
    },
    err=>{
        //判断响应状态码，401说明是未登录
        if(err.response && err.response.status===401){
            ElMessage.error("未登录，请先登录");
            router.push('/login')
            
        }
        else{
            ElMessage.error("服务异常")
        }
        return Promise.reject(err);//异步的状态转化成失败的状态
    }
)

export default instance;