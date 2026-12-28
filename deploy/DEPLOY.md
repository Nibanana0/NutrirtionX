# NutritionX 部署指南（腾讯云 CVM · Docker Compose）

服务器：`111.229.176.63`（Ubuntu 22.04，2核2G，已加 2G swap，已装 Docker 29.10.2 / Compose v5.8.1，镜像加速 `mirror.ccs.tencentyun.com`）

## 服务器目录结构

```
~/nutritionx/
├── docker-compose.yml
├── .env                         # 服务器上手动填写，不入 Git
├── backend/
│   ├── Dockerfile
│   └── app.jar                  # 本机 mvn package 产物
├── frontend/
│   ├── Dockerfile
│   ├── nginx.conf
│   └── dist/                    # 本机 npm run build 产物
└── mysql/init/
    └── 01-nutritionx.sql        # 数据库 dump（首次启动自动导入）
```

## 一、本机打包（已完成）

```powershell
# 后端 -> target\NutritionX-0.0.1-SNAPSHOT.jar
cd D:\项目库\NutrirtionX\NutritionX-behind
mvn -DskipTests package

# 前端 -> build\
cd D:\项目库\NutrirtionX\NutritionX-front
npm run build
```

## 二、上传文件到服务器（Windows PowerShell）

```powershell
# 1. 服务器建目录
ssh ubuntu@111.229.176.63 "mkdir -p ~/nutritionx/backend ~/nutritionx/frontend ~/nutritionx/mysql/init"

# 2. 部署文件
scp D:\项目库\NutrirtionX\deploy\docker-compose.yml D:\项目库\NutrirtionX\deploy\.env.example ubuntu@111.229.176.63:~/nutritionx/
scp D:\项目库\NutrirtionX\deploy\backend\Dockerfile ubuntu@111.229.176.63:~/nutritionx/backend/
scp D:\项目库\NutrirtionX\deploy\frontend\Dockerfile D:\项目库\NutrirtionX\deploy\frontend\nginx.conf ubuntu@111.229.176.63:~/nutritionx/frontend/

# 3. 构建产物（jar 约 235MB，耐心等）
scp D:\项目库\NutrirtionX\NutritionX-behind\target\NutritionX-0.0.1-SNAPSHOT.jar ubuntu@111.229.176.63:~/nutritionx/backend/app.jar
scp -r D:\项目库\NutrirtionX\NutritionX-front\build ubuntu@111.229.176.63:~/nutritionx/frontend/dist

# 4. 数据库初始化脚本
scp "D:\项目库\NutrirtionX\表结构+数据-dump.sql" ubuntu@111.229.176.63:~/nutritionx/mysql/init/01-nutritionx.sql
```

每条 scp 都会提示输入服务器密码（输入时不显示）。

## 三、服务器配置 .env

```bash
cd ~/nutritionx
cp .env.example .env
nano .env
```

填入 `MYSQL_ROOT_PASSWORD`（自己定一个强密码）和 `DASHSCOPE_API_KEY`（新的百炼 Key）；OSS 两项可先留空。保存：`Ctrl+O` 回车，退出：`Ctrl+X`。

## 四、启动

```bash
cd ~/nutritionx
docker compose up -d --build
```

首次会拉取 mysql / redis-stack / eclipse-temurin / nginx 镜像并构建后端前端镜像，2G 内存下可能需要几分钟。

查看状态与日志：

```bash
docker compose ps
docker compose logs -f backend      # 看到 Started NutritionXApplication 即成功；Ctrl+C 退出日志
```

## 五、验证

浏览器打开：

- `http://111.229.176.63`
- 若 80 端口被拦截，改开 `http://111.229.176.63:8080`

命令行自检：

```bash
curl -I http://localhost/            # 应返回 200
docker compose logs backend | tail -20
```

## 六、常用命令

```bash
docker compose ps                  # 查看容器状态
docker compose logs -f backend     # 后端日志
docker compose restart backend     # 只重启后端
docker compose down                # 停止并删除容器（数据卷保留）
docker compose up -d               # 重新启动
```

## 七、排错

| 现象 | 原因 / 处理 |
|---|---|
| 浏览器打不开，`curl localhost` 正常 | 安全组没放行 80/8080 端口 |
| 后端反复重启 | `docker compose logs backend` 看报错：多为 Key 为空、数据库未初始化完成、Redis 未就绪 |
| 上传图片 413 | 图片超过 20MB，或 Nginx `client_max_body_size` 未生效（需重新 build 前端镜像） |
| 舌诊接口 404 | Nginx 代理配置未按“去一层 /api”生效，检查 `nginx.conf` 后 `docker compose up -d --build frontend` |
| 刷新子页面 404 | 缺少 `try_files ... /index.html`，检查 `nginx.conf` |
| 内存不足 / 容器被杀 | 确认 swap 已生效（`free -h`），或调小 JVM/MySQL 参数 |
