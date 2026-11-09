# 部署指南

默认方案：基础设施（Nacos / Redis / RabbitMQ）与业务服务分成两个 compose 文件，
MySQL 使用宿主机实例。前端由 Nginx 托管，`/api` 反向代理到网关。

## 1. 构建后端 jar

```bash
mvn clean package -DskipTests
```

> 构建前先停掉本机正在运行的 Java 服务，否则 repackage 会因 jar 被占用而失败。
> 产物：`<module>/target/<module>-1.0.0-SNAPSHOT.jar`。

## 2. 准备环境变量

```bash
cp .env.example .env
```

必须确认的项：

| 变量 | 说明 |
|---|---|
| `MYSQL_HOST` / `MYSQL_USERNAME` / `MYSQL_PASSWORD` | compose 中会被覆盖为 `host.docker.internal`，账号要允许容器访问 |
| `OSS_ENDPOINT` / `OSS_BUCKET_NAME` | 必须与 bucket 实际地域一致；bucket 需公共读 |
| `OSS_ACCESS_KEY_ID` / `OSS_ACCESS_KEY_SECRET` | 上传功能所需 |
| `JWT_SECRET` | 生产环境务必替换默认值 |
| `MUSIC_INTERNAL_TOKEN` | 服务间 `/internal/**` 的共享密钥，生产环境务必替换 |

`.env` 已被 `.gitignore` 忽略，不要提交。

## 3. 启动基础设施

```bash
docker compose up -d
```

首次启动 Nacos 3 需要初始化管理员（只需一次）：

```bash
curl -X POST "http://localhost:8848/nacos/v3/auth/user/admin" -d "username=nacos&password=nacos"
```

## 4. 构建并启动业务服务 + 前端

```bash
docker compose -f deploy/docker-compose.app.yml up -d --build
```

网关暴露 `9000`，前端暴露 `80`。

## 5. 访问

- 前端：http://localhost
- 网关健康检查：http://localhost:9000/actuator/health
- Nacos 控制台：http://localhost:8080

## 6. 单独构建某个服务镜像

```bash
docker build -f deploy/Dockerfile.service \
  --build-arg JAR_FILE=music-auth/target/music-auth-1.0.0-SNAPSHOT.jar \
  -t music-dreamer/music-auth:1.0.0 .
```

## 7. 配置说明

- 业务容器通过 `NACOS_ADDR=music-nacos:8848` 注册/发现服务
- Redis / RabbitMQ 使用容器名 `music-redis` / `music-rabbitmq`
- MySQL 通过 `host.docker.internal` 访问宿主机，compose 中已加 `host-gateway` 映射
- 前端 Nginx 把 `/api/` 代理到 `music-gateway:9000`，并设置 `client_max_body_size 50m`
- SPA 使用 history 路由，Nginx 已配置 `try_files ... /index.html`

## 8. 常见问题

**容器连不上 MySQL**

MySQL 账号只允许 `localhost` 时容器会被拒绝。创建允许远程访问的账号，例如：

```sql
CREATE USER 'music'@'%' IDENTIFIED BY 'your-password';
GRANT ALL PRIVILEGES ON `music_%`.* TO 'music'@'%';
FLUSH PRIVILEGES;
```

然后把 `.env` 中的 `MYSQL_USERNAME` / `MYSQL_PASSWORD` 改成该账号。

**上传报 NoSuchBucket**

`OSS_BUCKET_NAME` 与 `OSS_ENDPOINT` 的地域不匹配，或 bucket 未创建。

**上传返回 413**

Nginx 的 `client_max_body_size` 或后端 `spring.servlet.multipart.max-file-size` 太小。

**服务启动报 UnsupportedClassVersionError**

镜像基于 JDK 21，正常不会出现；如果改用自定义基础镜像，确认是 21。

**前端刷新子路由 404**

确认使用的是 `vue/nginx.conf`（含 `try_files`），而不是默认 Nginx 配置。
