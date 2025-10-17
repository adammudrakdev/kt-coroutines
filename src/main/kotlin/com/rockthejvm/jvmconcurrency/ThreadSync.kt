package com.rockthejvm.jvmconcurrency

import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.thread
import kotlin.random.Random

object ThreadSync {
    var coffeeMachineInt: Int = 0
    var coffeeMachineAtomic: AtomicInteger = AtomicInteger(0)
    var coffeeMachineIntLock: Int = 0
    val lock: ReentrantLock = ReentrantLock()

    fun developerRaceCondition(index: Int) =
        Runnable {
            println("[$index] I'm a developer, I need coffee")
            Thread.sleep(Random.nextLong(1000))
            coffeeMachineInt++
            println("[$index] I got coffee")
        }

    fun developerAtomic(index: Int) =
        Runnable {
            println("[$index] I'm a developer, I need coffee")
            Thread.sleep(Random.nextLong(1000))
            coffeeMachineAtomic.getAndIncrement()
            println("[$index] I got coffee")
        }

    fun developerWithLock(index: Int) =
        Runnable {
            println("[$index] I'm a developer, I need coffee")
            Thread.sleep(Random.nextLong(1000))
            lock.lock()
            coffeeMachineIntLock++
            println("[$index] I got coffee")
            lock.unlock()
        }

    fun developersAndMaintenance() {
        val developers = (1 .. 10000).map {
            Thread(developerWithLock(it)) }
        developers.forEach { it.start() }

        val maintainer = thread {
            Thread.sleep(500)
            lock.lock()
            println("Maintenance in progress. Please wait...")
            Thread.sleep(4000)
            println("Maintenance complete.")
            lock.unlock()
        }
        developers.forEach { it.join() }
        maintainer.join()

        println("Coffee machine issued $coffeeMachineIntLock coffees")
    }

    fun startDeveloper() {
        for (i in (1..10000)) {
            Thread(developerWithLock(i)).start()
        }

        Thread.sleep(3000)
        println("Coffee machine has issued $coffeeMachineIntLock coffees.")
    }

    //deadlock
    var userStories = 0
    var estimation = 0
    val usLock = ReentrantLock()
    val estLock = ReentrantLock()

    fun manager() = Thread {
        println("I am PM, I need an estimation to proceed with user stories")
        estLock.lock()
        Thread.sleep(1000)
        usLock.lock()
        userStories = 4
        println("I am PM, user stories are completed.")
        estLock.unlock()
        usLock.unlock()
    }

    fun developer() = Thread {
        println("I'm am developer, I need user stories to make an estimation")
        usLock.lock()
        Thread.sleep(1000)
        estLock.lock()
        println("I am the developer, estimation is done.")
        estimation = 15
        usLock.unlock()
        estLock.unlock()
    }

    fun demoDeadlock() {
        manager().start()
        developer().start()
    }

    //livelock = multiple threads DO WORK, but don't make any progress
    data class Friend(val name: String) {
        var side = "right"
        val lock = ReentrantLock()

        fun bow(another: Friend) {
            println("$name: I am bowing to my friend ${another.name}")
            another.rise(this)
            println("$name: my friend ${another.name} has risen")
            another.pass(this)
            pass(another)
        }

        fun rise(another: Friend) {
            println("$name: I am rising to my friend ${another.name}")
        }

        fun switchSide() {
            lock.lock()
            side = if (side == "right") "left"
                   else "right"
            lock.unlock()
        }

        fun pass(another: Friend) {
            while (another.side == this.side) {
                println("$name: Oh, ${another.name}, please go first...")
                switchSide()
                bow(another)
            }
        }
    }

    fun demoLivelock() {
        val jacques = Friend("Jacques")
        val pierre = Friend("Pierre")

        Thread {jacques.bow(pierre)}.start()
        Thread {pierre.bow(jacques)}.start()
    }

    @JvmStatic
    fun main(args: Array<String>) {
        demoLivelock()
    }
}