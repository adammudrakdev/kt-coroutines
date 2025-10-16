package com.rockthejvm.jvmconcurrency

import kotlinx.coroutines.Runnable
import java.util.concurrent.Callable
import java.util.concurrent.Executors
import java.util.concurrent.Future
import kotlin.concurrent.thread

object ThreadsBasics {

    val takingTheBus: Runnable = Runnable {
        println("Getting in the bus")
        (0..10).forEach {
            println("${it * 10}% done")
            Thread.sleep(300)
        }
        println("Getting off the bus... I am done!")
    }

    fun runThread() {
        val thread = Thread(takingTheBus)
        thread.start()
    }

    fun runMultipleThreads() {
        val thread = thread { takingTheBus.run() }
        val listeningToPodcast = thread {
            println("Personal development")
            Thread.sleep(2000)
            println("I'm a new person now!")
        }
    }

    val scrollingSM = thread(start = false) {
        while (true) {
            try {
                println("Scrolling my SM")
                Thread.sleep(1000)
            } catch (_: Exception) {
                println("Interrupted scrolling!")
                return@thread
            }
        }
    }

    fun demoInterruption() {
        scrollingSM.start()
        Thread.sleep(5000)
        scrollingSM.interrupt()
        scrollingSM.join()
    }

    fun demoExecutorsFutures() {
        val executor = Executors.newFixedThreadPool(10)
        executor.submit {
            var i = 1
            (1..100).forEach {
                println("Counting to ${i++}")
            }
        }

        val future: Future<Int> = executor.submit(
            Callable {
                println("Computing the meaning of life")
                Thread.sleep(3000)
                42
            }
        )

        println("The meaning of life is ${future.get()}")
        executor.shutdown()
    }


    @JvmStatic
    fun main(args: Array<String>) {
        demoExecutorsFutures()
    }
}