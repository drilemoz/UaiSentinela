package alsistemas.uaisentinela.meucelular

import java.util.concurrent.CountDownLatch
import java.util.concurrent.atomic.AtomicInteger
import kotlin.concurrent.thread

fun main() {
    var checks = 0
    fun verify(value: Boolean) { check(value); checks++ }
    var now = 100L
    var reads = 0
    val cache = RecentTelemetry<Int>(1_000L) { now }
    fun read(force: Boolean = false) = cache.read(force) { ++reads }
    verify(read() == 1)
    for (age in 0L..999L) { now = 100L + age; verify(read() == 1) }
    now = 1100L; verify(read() == 2)
    verify(read(true) == 3)
    verify(read() == 3)
    now = 1099L; verify(read() == 4)
    cache.clear(); verify(read() == 5)
    verify(runCatching { cache.read(force = true) { error("failure") } }.isFailure)
    verify(read() == 6)
    now += 1000L
    verify(runCatching { cache.read { error("expired") } }.isFailure)
    verify(read() == 7)
    val counter = AtomicInteger()
    val concurrent = RecentTelemetry<Int>(2_000L) { 0L }
    val start = CountDownLatch(1)
    val results = java.util.Collections.synchronizedList(mutableListOf<Int>())
    val threads = List(16) { thread { start.await(); results.add(concurrent.read { counter.incrementAndGet() }) } }
    start.countDown(); threads.forEach { it.join() }
    verify(counter.get() == 1)
    verify(results.size == 16 && results.all { it == 1 })
    verify(runCatching { RecentTelemetry<Int>(0L) { 0L } }.isFailure)
    println("RecentTelemetry: $checks verificações aprovadas")
}
