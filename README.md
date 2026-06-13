# LRS Sharding Demo — PostgreSQL + Docker Compose

Giả lập sharding 3 shard PostgreSQL trên 1 VPS với Spring Boot.

## Kiến trúc

```
Spring Boot App (8080)
        │
   ShardRouter
   actor_id % 3
   ┌─────┼─────┐
   │     │     │
Shard0 Shard1 Shard2
(5432) (5433) (5434)
```

## Chạy nhanh

```bash
# 1. Khởi động tất cả container
docker compose up -d

# 2. Xem log app
docker compose logs -f lrs-app

# 3. Chạy test demo
chmod +x test-sharding.sh
./test-sharding.sh
```

## API endpoints

| Method | URL | Mô tả |
|--------|-----|-------|
| POST | /statements | Lưu statement (tự chọn shard) |
| GET | /statements/actor/{id} | Lấy theo actor (1 shard) |
| GET | /statements?limit=20 | Tất cả (scatter-gather) |
| GET | /statements/debug/shard?actorId=x | Xem actor vào shard nào |
| GET | /statements/stats | Số rows mỗi shard |

## Cách tự test thủ công

```bash
# Lưu statement
curl -X POST http://localhost:8080/statements \
  -H "Content-Type: application/json" \
  -d '{
    "actorId": "user-123",
    "actorName": "Nguyen Van A",
    "verbId": "http://adlnet.gov/expapi/verbs/completed",
    "objectId": "http://example.com/course/1"
  }'

# Xem user-123 vào shard nào
curl http://localhost:8080/statements/debug/shard?actorId=user-123

# Xem phân phối
curl http://localhost:8080/statements/stats
```

## Kết nối thẳng vào từng shard

```bash
# Shard 0
psql -h localhost -p 5432 -U lrs -d lrs_shard0

# Shard 1
psql -h localhost -p 5433 -U lrs -d lrs_shard1

# Shard 2
psql -h localhost -p 5434 -U lrs -d lrs_shard2

# Đếm rows mỗi shard
SELECT COUNT(*) FROM statements;
```

## Nhược điểm cần hiểu

1. **Cross-shard query không làm được** —
   `SELECT * FROM statements WHERE verb_id = 'x'` phải query 3 shard rồi gộp (scatter-gather), chậm hơn.

2. **Reshard rất đau** — nếu muốn đổi từ 3 shard lên 4 shard,
   phải migrate lại toàn bộ data vì hash key thay đổi.

3. **Transaction cross-shard không có** — nếu cần atomic write
   vào 2 shard khác nhau, phải dùng saga pattern hoặc 2PC.
