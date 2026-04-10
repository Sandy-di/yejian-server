#!/bin/bash
# deploy.sh - 业鉴后端一键部署脚本
# 使用: ./deploy.sh [start|stop|restart|status]

set -e

COMPOSE_FILE="/opt/yejian/docker-compose.yml"
ENV_FILE="/opt/yejian/.env"

start() {
    echo "🚀 启动业鉴后端服务..."
    if [ ! -f "$ENV_FILE" ]; then
        echo "⚠️  未找到 .env 文件，请先创建并填写配置"
        echo "参考 .env.example"
        exit 1
    fi
    docker compose -f "$COMPOSE_FILE" --env-file "$ENV_FILE" up -d
    echo "✅ 服务已启动"
    status
}

stop() {
    echo "🛑 停止业鉴后端服务..."
    docker compose -f "$COMPOSE_FILE" down
    echo "✅ 服务已停止"
}

restart() {
    echo "🔄 重启业鉴后端服务..."
    stop
    sleep 2
    start
}

status() {
    echo "📊 服务状态:"
    docker compose -f "$COMPOSE_FILE" ps
}

logs() {
    docker compose -f "$COMPOSE_FILE" logs -f --tail=100
}

case "$1" in
    start)   start ;;
    stop)    stop ;;
    restart) restart ;;
    status)  status ;;
    logs)    logs ;;
    *)
        echo "用法: $0 {start|stop|restart|status|logs}"
        exit 1
        ;;
esac
