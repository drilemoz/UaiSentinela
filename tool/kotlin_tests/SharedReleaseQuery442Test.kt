package alsistemas.uaisentinela.launcher

import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong
import kotlin.concurrent.thread

fun main() {
    var checks = 0
    fun expect(value: Boolean) { check(value) { "Falha na verificação ${checks+1}" }; checks++ }
    val time = AtomicLong(100)
    var calls = 0
    var fail = false
    val q = SharedReleaseQuery(time::get) {
        calls++
        if (fail) error("offline")
        "release-$calls"
    }
    expect(q.query(false, time.get()) == "release-1")
    time.set(101)
    expect(q.query(false, time.get()) == "release-1")
    time.set(60_099)
    expect(q.query(false, time.get()) == "release-1")
    time.set(60_100)
    expect(q.query(false, time.get()) == "release-2")
    time.incrementAndGet()
    expect(q.query(true, time.get()) == "release-3")
    expect(q.query(true, time.get()-1) == "release-3")
    fail = true
    time.incrementAndGet()
    expect(runCatching { q.query(true, time.get()) }.isFailure)
    time.incrementAndGet()
    expect(runCatching { q.query(false, time.get()) }.isFailure)
    expect(calls == 4)
    fail = false
    time.incrementAndGet()
    expect(q.query(true, time.get()) == "release-5")
    expect(calls == 5)
    // Manual requests that arrived while a network operation was underway coalesce.
    val entered = CountDownLatch(1)
    val unblock = CountDownLatch(1)
    val concurrentCalls = AtomicInteger()
    val results = java.util.concurrent.ConcurrentLinkedQueue<String>()
    val clock = AtomicLong(1000)
    val shared = SharedReleaseQuery(clock::get) {
        concurrentCalls.incrementAndGet()
        entered.countDown()
        check(unblock.await(5, TimeUnit.SECONDS))
        clock.set(1002)
        "same"
    }
    val first = thread { results.add(shared.query(false, 1000)) }
    expect(entered.await(5, TimeUnit.SECONDS))
    val second = thread { results.add(shared.query(true, 1001)) }
    unblock.countDown()
    first.join(5000); second.join(5000)
    expect(!first.isAlive && !second.isAlive)
    expect(concurrentCalls.get() == 1)
    expect(results.size == 2 && results.all { it == "same" })
    println("$checks verificações de consulta compartilhada aprovadas")
}
