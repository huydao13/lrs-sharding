#!/bin/bash
# test-sharding.sh — demo sharding hoạt động thế nào
# Chạy: chmod +x test-sharding.sh && ./test-sharding.sh

BASE="http://localhost:8080"

echo "======================================"
echo " DEMO SHARDING LRS"
echo "======================================"

echo ""
echo "1. Gửi 9 statements từ 9 actor khác nhau..."
for i in {1..9}; do
  curl -s -X POST "$BASE/statements" \
    -H "Content-Type: application/json" \
    -d "{
      \"actorId\":   \"user-$i\",
      \"actorName\": \"Nguyen Van $i\",
      \"verbId\":    \"http://adlnet.gov/expapi/verbs/completed\",
      \"objectId\":  \"http://example.com/course/$i\"
    }" | python3 -m json.tool 2>/dev/null | grep -E "id|actorId|shardKey"
  echo ""
done

echo ""
echo "2. Xem phân phối rows mỗi shard..."
curl -s "$BASE/statements/stats" | python3 -m json.tool

echo ""
echo "3. Debug — user-1 vào shard nào?"
curl -s "$BASE/statements/debug/shard?actorId=user-1" | python3 -m json.tool

echo ""
echo "4. Debug — user-2 vào shard nào?"
curl -s "$BASE/statements/debug/shard?actorId=user-2" | python3 -m json.tool

echo ""
echo "5. Query statements của user-1 (chỉ hit 1 shard)..."
curl -s "$BASE/statements/actor/user-1" | python3 -m json.tool

echo ""
echo "6. Query tất cả (scatter-gather 3 shard)..."
curl -s "$BASE/statements?limit=5" | python3 -m json.tool

echo ""
echo "======================================"
echo " XONG — kiểm tra log app để thấy SQL"
echo "======================================"
