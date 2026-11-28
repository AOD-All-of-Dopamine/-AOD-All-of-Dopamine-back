#!/usr/bin/env bash
# 운영 RDS 덤프 + verify(런북 §2, §6B-4). 운영 DB 접속이라 사용자가 직접 실행한다.
# 맥 세션의 `!` 는 main-server 가 아니라 macOS 호스트에서 돌므로 이렇게 부른다:
#   orb -m main-server bash ~/-AOD-All-of-Dopamine-back/deploy/main-server/final-dump.sh
# 성공 출력: 덤프 크기, 18, STAMP=YYYYMMDD-HHMM
set -euo pipefail
cd "$(dirname "$0")"

RDS_HOST=$(grep '^RDS_HOST=' .env | cut -d= -f2-)
[ -n "$RDS_HOST" ] || { echo "RDS_HOST 가 .env 에 없다" >&2; exit 1; }
[ -r "$HOME/.pgpass-rds" ] || { echo "$HOME/.pgpass-rds 가 없다" >&2; exit 1; }

OUT=/srv/aod-backups
STAMP=$(TZ=Asia/Seoul date +%Y%m%d-%H%M)
DOCKER="docker"
docker info > /dev/null 2>&1 || DOCKER="sudo docker"

$DOCKER run --rm -v "$HOME/.pgpass-rds:/pgpass:ro" -e PGPASSFILE=/pgpass -v "$OUT:/out" postgres:17 pg_dump -h "$RDS_HOST" -U postgres -d postgres -Fd -j4 -Z1 -f "/out/rds-$STAMP"
$DOCKER run --rm -v "$HOME/.pgpass-rds:/pgpass:ro" -e PGPASSFILE=/pgpass -v "$PWD/verify.sql:/verify.sql:ro" postgres:17 psql -h "$RDS_HOST" -U postgres -d postgres -X -q -At -F ' ' -f /verify.sql > "$OUT/rds-$STAMP.verify"

sudo du -sh "$OUT/rds-$STAMP"
wc -l < "$OUT/rds-$STAMP.verify"
echo "STAMP=$STAMP"
