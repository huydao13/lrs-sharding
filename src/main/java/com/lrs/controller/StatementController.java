package com.lrs.controller;

import com.lrs.config.ShardRouter;
import com.lrs.model.Statement;
import com.lrs.repository.ShardStatementRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/statements")
public class StatementController {

    private final ShardStatementRepository repository;
    private final ShardRouter shardRouter;

    public StatementController(ShardStatementRepository repository,
                               ShardRouter shardRouter) {
        this.repository  = repository;
        this.shardRouter = shardRouter;
    }

    // POST /statements — lưu 1 statement
    @PostMapping
    public ResponseEntity<Statement> save(@RequestBody Statement stmt) {
        Statement saved = repository.save(stmt);
        return ResponseEntity.ok(saved);
    }

    // GET /statements/actor/{actorId} — lấy statements của 1 actor
    // Chỉ query 1 shard → nhanh
    @GetMapping("/actor/{actorId}")
    public ResponseEntity<List<Statement>> findByActor(
            @PathVariable String actorId) {
        return ResponseEntity.ok(repository.findByActorId(actorId));
    }

    // GET /statements?limit=20 — lấy tất cả (scatter-gather 3 shard)
    @GetMapping
    public ResponseEntity<List<Statement>> findAll(
            @RequestParam(defaultValue = "20") int limit) {
        return ResponseEntity.ok(repository.findAll(limit));
    }

    // GET /statements/debug/shard?actorId=user-123 — xem actor vào shard nào
    @GetMapping("/debug/shard")
    public ResponseEntity<Map<String, Object>> debugShard(
            @RequestParam String actorId) {
        int shardIndex = shardRouter.getShardIndex(actorId);
        return ResponseEntity.ok(Map.of(
            "actorId",    actorId,
            "shardIndex", shardIndex,
            "shardDb",    "lrs_shard" + shardIndex
        ));
    }

    // GET /statements/stats — xem số rows mỗi shard
    @GetMapping("/stats")
    public ResponseEntity<List<String>> stats() {
        return ResponseEntity.ok(repository.getShardStats());
    }
}
