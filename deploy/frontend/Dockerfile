# 前端镜像：Nginx 托管打包后的静态文件，并反向代理 /api 到后端
FROM nginx:1.27-alpine

COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY dist/ /usr/share/nginx/html/

EXPOSE 80
