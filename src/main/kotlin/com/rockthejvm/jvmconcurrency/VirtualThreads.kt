package com.rockthejvm.jvmconcurrency

import kotlinx.coroutines.Runnable
import java.util.concurrent.Executors
import kotlin.random.Random

object VirtualThreads {
    // JVM Threads -> needs 1-to-1 OS threads -> needs CPUs(can be multiple)
    // Virtual threads (JVM Schedular) -> OS threads -> CPUs

    fun indefinitely() {
        val threads = (1 .. 1_000_000).map { i ->
            println("$i virtual thread started")
            Thread.ofVirtual().start {
                while (true) {
                }
            }
        }
        Thread.sleep(10_000)
        println("All VT started successfully")
    }

    fun demoVirtualThreadFactory() {
        val factory = Thread.ofVirtual().name("rtjvm-", 0).factory()
        val threads = (1..1_000_000).map { i ->
            factory.newThread {
                while (true) {
                    Thread.sleep(Random.nextLong(1000))
                    println("[${Thread.currentThread().name}] I am a virtual thread")
                }
            }.start()
        }

        Thread.sleep(5000)
        println("all threads started")
    }

    fun demoVirtualThreadExecutor() {
        val executor = Executors.newVirtualThreadPerTaskExecutor()
        val threads = (1..1_000_000).map { i ->
            executor.submit {
                while (true) {
                    Thread.sleep(Random.nextLong(1000))
                    println("[${Thread.currentThread().name}] I am a task running on a virtual thread from executor")
                }
            }
        }

        Thread.sleep(5000)
        println("all threads started")
    }

    fun threadWhichWillNeverYield() =
        Runnable {
            println("I am a virtual that will never block")
            while (true) {

            }
        }

    fun threadWhichWantsToRun() =
        Runnable {
            println("If this prints, I have successfully started")
        }

    fun cooperativeFailureDemo() {
        val factory = Thread.ofVirtual().name("mini-thread-", 0).factory()
        val executor = Executors.newThreadPerTaskExecutor(factory)

        executor.submit(threadWhichWillNeverYield())
        executor.submit(threadWhichWantsToRun())

        Thread.sleep(5000)
    }

    @JvmStatic
    fun main(args: Array<String>) {
        cooperativeFailureDemo()
    }
}