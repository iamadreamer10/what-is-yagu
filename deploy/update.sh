#!/usr/bin/env bash
# 서버가 5분마다 돌려서 GHCR의 새 이미지를 가져와 반영한다 (D-082).
# 서버의 crontab:  */5 * * * * $HOME/yagu/update.sh
# 이미지가 그대로면 `up -d`는 아무것도 바꾸지 않는다. 바뀐 컨테이너만 새로 만든다.
set -euo pipefail

cd "$(dirname "$0")"

# 앞의 실행이 아직 안 끝났으면(이미지 받는 중 등) 이번 실행은 건너뛴다
exec 9>/tmp/yagu-update.lock
flock -n 9 || exit 0

docker compose pull --quiet
out=$(docker compose up -d --remove-orphans 2>&1)

# 바뀐 게 있을 때만 기록을 남긴다
if echo "$out" | grep -qE "Recreated|Created|Started"; then
  echo "$(date '+%F %T') 새 이미지 반영" >> update.log
  echo "$out" >> update.log
fi

# 쓰지 않는 옛 이미지를 지워 디스크(20GB)가 차지 않게 한다
docker image prune -f > /dev/null
