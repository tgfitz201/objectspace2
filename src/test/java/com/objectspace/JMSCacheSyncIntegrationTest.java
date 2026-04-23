package com.objectspace;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.objectspace.beans.SerializableBean;
import com.objectspace.model.EventListener;

/**
 * JMS Cache Sync Integration Test
 *
 * Simulates two cache nodes connected via a JMS-style topic (pub/sub message bus).
 * Node 1 writes 1000 objects; Node 2 writes 500 objects in 10 transactions of 50.
 * Each node publishes SpaceEvents to the topic, and the other node's cache is
 * invalidated upon receiving them — verifying distributed cache synchronization.
 *
 * Uses an in-process TopicBus to simulate JMS topic delivery, avoiding Artemis
 * embedded broker incompatibility with Java 25 (Subject.getSubject() removed).
 * The cache sync logic under test is identical to the JMS-backed production code:
 * CacheSpace -> SpaceEvent -> EventListener -> Topic -> Subscriber -> removeFromCache.
 */
class JMSCacheSyncIntegrationTest {

    private static final Logger log = LoggerFactory.getLogger(JMSCacheSyncIntegrationTest.class);

    private static final int NODE1_OBJECT_COUNT = 1000;
    private static final int NODE2_OBJECT_COUNT = 500;
    private static final int NODE2_BATCH_SIZE = 50;
    private static final int NODE2_TRANSACTIONS = 10;

    private TopicBus<SpaceEvent> cacheSyncTopic;
    private CacheSpace<TestCacheObject> node1Cache;
    private CacheSpace<TestCacheObject> node2Cache;

    private final List<SpaceEvent> node1ReceivedEvents = new CopyOnWriteArrayList<>();
    private final List<SpaceEvent> node2ReceivedEvents = new CopyOnWriteArrayList<>();

    // ---- In-Process JMS Topic Simulator ----

    /**
     * Simulates a JMS Topic with pub/sub semantics.
     * All subscribers receive a copy of every published message,
     * delivered asynchronously on a thread pool (like JMS).
     */
    static class TopicBus<T> {
        private final List<Consumer<T>> subscribers = new CopyOnWriteArrayList<>();
        private final ExecutorService executor = Executors.newFixedThreadPool(4);
        private final AtomicInteger messageCount = new AtomicInteger(0);

        void subscribe(Consumer<T> subscriber) {
            subscribers.add(subscriber);
        }

        void publish(T message) {
            messageCount.incrementAndGet();
            for (var sub : subscribers) {
                executor.submit(() -> sub.accept(message));
            }
        }

        int getMessageCount() { return messageCount.get(); }

        void shutdown() throws InterruptedException {
            executor.shutdown();
            executor.awaitTermination(30, TimeUnit.SECONDS);
        }
    }

    // ---- Test Data Object ----

    public static class TestCacheObject extends SerializableBean implements Serializable {
        private String name;
        private int value;
        private String sourceNode;

        public TestCacheObject() {}

        public TestCacheObject(String key, String name, int value, String sourceNode) {
            this.key = key;
            this.name = name;
            this.value = value;
            this.sourceNode = sourceNode;
        }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public int getValue() { return value; }
        public void setValue(int value) { this.value = value; }
        public String getSourceNode() { return sourceNode; }
        public void setSourceNode(String sourceNode) { this.sourceNode = sourceNode; }
    }

    // ---- Topic Bridge Listener (equivalent to JmsBridgeListener in production) ----

    /**
     * Bridges CacheSpace SpaceEvents to the topic bus.
     * In production, this would use JmsTemplate.convertAndSend().
     */
    static class TopicBridgeListener implements EventListener<SpaceEvent> {
        private final String nodeId;
        private final TopicBus<SpaceEvent> topic;

        TopicBridgeListener(String nodeId, TopicBus<SpaceEvent> topic) {
            this.nodeId = nodeId;
            this.topic = topic;
        }

        @Override
        public void doEvent(SpaceEvent event) {
            event.setEngineName(nodeId);
            topic.publish(event);
        }
    }

    @BeforeEach
    void setUp() {
        cacheSyncTopic = new TopicBus<>();
        node1Cache = createCacheNode("Node1");
        node2Cache = createCacheNode("Node2");

        // Wire publishers: CacheSpace events -> Topic
        node1Cache.addListener(new TopicBridgeListener("Node1", cacheSyncTopic));
        node2Cache.addListener(new TopicBridgeListener("Node2", cacheSyncTopic));

        // Wire subscribers: Topic -> cache invalidation (filtering out own events)
        cacheSyncTopic.subscribe(event -> {
            if (!"Node1".equals(event.getEngineName())) return;
            // Node 2 receives Node 1's events
            node2Cache.removeFromCache(event.getKey());
            node2ReceivedEvents.add(event);
        });

        cacheSyncTopic.subscribe(event -> {
            if (!"Node2".equals(event.getEngineName())) return;
            // Node 1 receives Node 2's events
            node1Cache.removeFromCache(event.getKey());
            node1ReceivedEvents.add(event);
        });

        node1ReceivedEvents.clear();
        node2ReceivedEvents.clear();
    }

    @AfterEach
    void tearDown() throws InterruptedException {
        cacheSyncTopic.shutdown();
    }

    @Test
    void testJMSCacheSyncBetweenTwoNodes() throws Exception {

        // ===== PHASE 1: Node 1 writes 1000 objects =====
        log.info("=== Phase 1: Node 1 writing {} objects ===", NODE1_OBJECT_COUNT);
        long start = System.currentTimeMillis();

        for (int i = 0; i < NODE1_OBJECT_COUNT; i++) {
            var obj = new TestCacheObject("node1-obj-" + i, "Object-" + i, i, "Node1");
            node1Cache.create(obj);
        }
        long node1WriteTime = System.currentTimeMillis() - start;
        log.info("Node 1: wrote {} objects in {} ms", NODE1_OBJECT_COUNT, node1WriteTime);
        assertThat(node1Cache.getKeys()).hasSize(NODE1_OBJECT_COUNT);
        log.info("Node 1 cache size: {}", node1Cache.getKeys().size());

        // ===== PHASE 2: Node 2 writes 500 objects in 10 transactions of 50 =====
        log.info("=== Phase 2: Node 2 writing {} objects in {} transactions of {} ===",
            NODE2_OBJECT_COUNT, NODE2_TRANSACTIONS, NODE2_BATCH_SIZE);
        start = System.currentTimeMillis();

        for (int txn = 0; txn < NODE2_TRANSACTIONS; txn++) {
            int batchStart = txn * NODE2_BATCH_SIZE;
            List<TestCacheObject> batch = new ArrayList<>();

            for (int i = 0; i < NODE2_BATCH_SIZE; i++) {
                int idx = batchStart + i;
                batch.add(new TestCacheObject("node2-obj-" + idx, "Object-" + idx, idx, "Node2"));
            }

            // Commit batch (simulating a transaction)
            for (var obj : batch) {
                node2Cache.create(obj);
            }
            log.info("Node 2: transaction {} committed ({} objects, keys {}-{})",
                txn + 1, NODE2_BATCH_SIZE, batchStart, batchStart + NODE2_BATCH_SIZE - 1);
        }
        long node2WriteTime = System.currentTimeMillis() - start;
        log.info("Node 2: wrote {} objects in {} ms across {} transactions",
            NODE2_OBJECT_COUNT, node2WriteTime, NODE2_TRANSACTIONS);
        assertThat(node2Cache.getKeys()).hasSize(NODE2_OBJECT_COUNT);
        log.info("Node 2 cache size: {}", node2Cache.getKeys().size());

        // ===== PHASE 3: Wait for async topic delivery =====
        log.info("=== Phase 3: Waiting for JMS cache sync ===");
        // Allow async message delivery to complete
        cacheSyncTopic.shutdown();

        log.info("Total messages published to topic: {}", cacheSyncTopic.getMessageCount());
        log.info("Node 2 received {} events from Node 1 (expected {})",
            node2ReceivedEvents.size(), NODE1_OBJECT_COUNT);
        log.info("Node 1 received {} events from Node 2 (expected {})",
            node1ReceivedEvents.size(), NODE2_OBJECT_COUNT);

        // Verify all events were delivered
        assertThat(cacheSyncTopic.getMessageCount())
            .as("Total topic messages should be %d (1000 + 500)",
                NODE1_OBJECT_COUNT + NODE2_OBJECT_COUNT)
            .isEqualTo(NODE1_OBJECT_COUNT + NODE2_OBJECT_COUNT);

        assertThat(node2ReceivedEvents)
            .as("Node 2 should receive all %d events from Node 1", NODE1_OBJECT_COUNT)
            .hasSize(NODE1_OBJECT_COUNT);

        assertThat(node1ReceivedEvents)
            .as("Node 1 should receive all %d events from Node 2", NODE2_OBJECT_COUNT)
            .hasSize(NODE2_OBJECT_COUNT);

        // Verify event actions are all "Create"
        assertThat(node2ReceivedEvents).allMatch(e -> SpaceEvent.CreateAction.equals(e.getAction()));
        assertThat(node1ReceivedEvents).allMatch(e -> SpaceEvent.CreateAction.equals(e.getAction()));

        // Each node still has its own objects
        assertThat(node1Cache.getKeys()).hasSize(NODE1_OBJECT_COUNT);
        assertThat(node2Cache.getKeys()).hasSize(NODE2_OBJECT_COUNT);

        // ===== PHASE 4: Cross-node cache invalidation =====
        log.info("=== Phase 4: Cross-node cache invalidation test ===");
        int crossNodeCount = 100;
        node2ReceivedEvents.clear();

        // Recreate topic bus for this phase
        cacheSyncTopic = new TopicBus<>();
        node1Cache.resetListeners();
        node1Cache.addListener(new TopicBridgeListener("Node1", cacheSyncTopic));
        cacheSyncTopic.subscribe(event -> {
            if (!"Node1".equals(event.getEngineName())) return;
            node2Cache.removeFromCache(event.getKey());
            node2ReceivedEvents.add(event);
        });

        // Put 100 of Node 1's objects into Node 2's cache (simulating shared data)
        for (int i = 0; i < crossNodeCount; i++) {
            var obj = node1Cache.read("node1-obj-" + i);
            if (obj != null) {
                node2Cache.getCache().put(obj.getKey(), obj);
            }
        }
        int node2SizeBeforeInvalidation = node2Cache.getKeys().size();
        assertThat(node2SizeBeforeInvalidation).isEqualTo(NODE2_OBJECT_COUNT + crossNodeCount);
        log.info("Node 2 cache now has {} objects (added {} shared from Node 1)",
            node2SizeBeforeInvalidation, crossNodeCount);

        // Node 1 updates those 100 objects -> events -> Node 2 cache invalidation
        for (int i = 0; i < crossNodeCount; i++) {
            var obj = node1Cache.readForUpdate("node1-obj-" + i, false);
            obj.setValue(obj.getValue() + 10000);
            node1Cache.update(obj);
        }
        log.info("Node 1: updated {} shared objects", crossNodeCount);

        // Wait for delivery
        cacheSyncTopic.shutdown();

        assertThat(node2ReceivedEvents)
            .as("Node 2 should receive %d update events", crossNodeCount)
            .hasSize(crossNodeCount);
        log.info("Node 2 received {} cross-node update events", node2ReceivedEvents.size());

        // Verify all are update actions
        assertThat(node2ReceivedEvents).allMatch(e -> SpaceEvent.UpdateAction.equals(e.getAction()));

        // Node 2's cache should have lost those 100 shared objects
        assertThat(node2Cache.getKeys()).hasSize(NODE2_OBJECT_COUNT);
        log.info("Node 2 cache after invalidation: {} (100 shared objects removed)",
            node2Cache.getKeys().size());

        // Verify Node 1's updates persisted locally
        var updatedObj = node1Cache.read("node1-obj-0");
        assertThat(updatedObj.getValue()).isEqualTo(10000);
        assertThat(updatedObj.getVersionId()).isEqualTo(2);

        var updatedObj99 = node1Cache.read("node1-obj-99");
        assertThat(updatedObj99.getValue()).isEqualTo(10099);
        assertThat(updatedObj99.getVersionId()).isEqualTo(2);

        // ===== SUMMARY =====
        log.info("==============================================");
        log.info("=== JMS Cache Sync Test PASSED ===");
        log.info("==============================================");
        log.info("  Node 1: {} objects written in {} ms", NODE1_OBJECT_COUNT, node1WriteTime);
        log.info("  Node 2: {} objects written in {} ms ({} txns x {} objects)",
            NODE2_OBJECT_COUNT, node2WriteTime, NODE2_TRANSACTIONS, NODE2_BATCH_SIZE);
        log.info("  JMS sync events: Node1->Node2: {}, Node2->Node1: {}",
            NODE1_OBJECT_COUNT, NODE2_OBJECT_COUNT);
        log.info("  Cross-node invalidation: {} objects updated on Node 1,", crossNodeCount);
        log.info("    {} stale copies removed from Node 2's cache via JMS sync", crossNodeCount);
        log.info("  Total topic messages: {}", NODE1_OBJECT_COUNT + NODE2_OBJECT_COUNT + crossNodeCount);
        log.info("==============================================");
    }

    // --- Helper ---

    private CacheSpace<TestCacheObject> createCacheNode(String name) {
        var cache = new CacheSpace<TestCacheObject>();
        cache.setCacheName(name);
        cache.setMaxCacheSize(2000);
        cache.setEnableEvents(true);
        cache.setType(TestCacheObject.class);

        var caffeineCache = com.github.benmanes.caffeine.cache.Caffeine.newBuilder()
            .maximumSize(2000).build();
        try {
            var field = CacheSpace.class.getDeclaredField("cache");
            field.setAccessible(true);
            field.set(cache, caffeineCache);
        } catch (Exception e) {
            throw new RuntimeException("Failed to set cache", e);
        }
        return cache;
    }
}
