#!/usr/bin/env bash
#
# CRM 一键部署脚本（Linux + Docker）
# 用法：
#   chmod +x deploy.sh
#   ./deploy.sh            # 构建并启动
#   ./deploy.sh logs       # 查看应用日志
#   ./deploy.sh restart    # 重启
#   ./deploy.sh down       # 停止并移除容器（保留数据）
#   ./deploy.sh rebuild    # 改动代码后重新构建并启动
#
set -euo pipefail

cd "$(dirname "$0")"

# 选择 docker compose 命令（新版插件式 or 旧版独立命令）
if docker compose version >/dev/null 2>&1; then
  DC="docker compose"
elif command -v docker-compose >/dev/null 2>&1; then
  DC="docker-compose"
else
  echo "[ERROR] 未检测到 docker compose，请先安装 Docker 与 Compose 插件。" >&2
  exit 1
fi

# 确保存在 .env
if [ ! -f .env ]; then
  echo "[INFO] 未发现 .env，正在从 .env.example 复制，请务必修改其中的数据库密码！"
  cp .env.example .env
fi

ACTION="${1:-up}"

case "$ACTION" in
  up|start)
    echo "[INFO] 构建镜像并启动容器..."
    $DC up -d --build
    echo "[INFO] 当前容器状态："
    $DC ps
    echo "[OK] 部署完成。应用地址：http://<服务器IP>:$(grep -E '^APP_PORT=' .env | cut -d= -f2)"
    ;;
  rebuild)
    echo "[INFO] 重新构建并启动..."
    $DC up -d --build --force-recreate
    $DC ps
    ;;
  restart)
    $DC restart
    $DC ps
    ;;
  logs)
    $DC logs -f --tail=200 app
    ;;
  down|stop)
    echo "[INFO] 停止并移除容器（数据卷保留）..."
    $DC down
    ;;
  *)
    echo "未知命令：$ACTION（可用：up | rebuild | restart | logs | down）" >&2
    exit 1
    ;;
esac
